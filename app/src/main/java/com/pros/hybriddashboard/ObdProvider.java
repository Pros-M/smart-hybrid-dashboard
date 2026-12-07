package com.pros.hybriddashboard;
import android.Manifest;import android.bluetooth.*;import android.content.*;import android.content.pm.PackageManager;import android.os.Build;import androidx.core.content.ContextCompat;
import java.io.*;import java.nio.charset.StandardCharsets;import java.util.*;import java.util.UUID;
public class ObdProvider {
 public interface Listener{void update(VehicleData d);void error(String s);}
 private final Context ctx;private BluetoothSocket socket;private volatile boolean active;
 public ObdProvider(Context c){ctx=c.getApplicationContext();}
 public void start(Listener l){if(Build.VERSION.SDK_INT>=31&&ContextCompat.checkSelfPermission(ctx,Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED){l.error("Nearby Devices permission is required.");return;}new Thread(()->run(l),"OBD-reader").start();}
 private void run(Listener l){try{
 BluetoothAdapter a=BluetoothAdapter.getDefaultAdapter();if(a==null||!a.isEnabled())throw new Exception("Bluetooth is unavailable or switched off.");
 BluetoothDevice chosen=null;Set<BluetoothDevice> paired=a.getBondedDevices();
 for(BluetoothDevice d:paired){String n=d.getName();if(n!=null&&(n.toLowerCase().contains("obd")||n.toLowerCase().contains("elm")||n.toLowerCase().contains("vgate"))) {chosen=d;break;}}
 if(chosen==null&&paired.size()==1)chosen=paired.iterator().next();
 if(chosen==null)throw new Exception("No paired OBD adapter found. Pair the ELM327 device in Android Bluetooth settings first.");
 socket=chosen.createRfcommSocketToServiceRecord(UUID.fromString("00001101-0000-1000-8000-00805F9B34FB"));socket.connect();active=true;
 InputStream in=socket.getInputStream();OutputStream out=socket.getOutputStream();
 cmd(out,in,"ATZ");cmd(out,in,"ATE0");cmd(out,in,"ATL0");cmd(out,in,"ATS0");cmd(out,in,"ATH0");cmd(out,in,"ATSP0");
 String supported=cmd(out,in,"0100");if(!supported.replace(" ","").contains("4100"))throw new Exception("No valid generic OBD-II response to PID support query.");
 while(active){VehicleData d=new VehicleData(VehicleData.Source.STANDARD_OBD);
 read(d,out,in,"010C","rpm",0);read(d,out,in,"010D","speed",1);read(d,out,in,"0105","coolant",2);
 read(d,out,in,"0104","load",3);read(d,out,in,"0111","throttle",4);read(d,out,in,"0142","voltage",5);
 read(d,out,in,"012F","fuel",6);read(d,out,in,"015E","fuelrate",7);l.update(d);Thread.sleep(1200);}
 }catch(Exception e){l.error(e.getMessage()==null?"OBD connection failed":e.getMessage());}finally{stop();}}
 private void read(VehicleData d,OutputStream o,InputStream i,String pid,String key,int f)throws Exception{
 String raw=cmd(o,i,pid).replaceAll("[^0-9A-Fa-f]","").toUpperCase();String marker="41"+pid.substring(2);int p=raw.indexOf(marker);if(p<0||raw.length()<p+6)return;
 int x=Integer.parseInt(raw.substring(p+4,p+6),16),y=raw.length()>=p+8?Integer.parseInt(raw.substring(p+6,p+8),16):0;double v;
 switch(f){case 0:v=(x*256+y)/4.0;break;case 1:v=x;break;case 2:v=x-40;break;case 3:case 4:case 6:v=x*100.0/255;break;case 5:v=(x*256+y)/1000.0;break;case 7:v=(x*256+y)*.05;break;default:return;}d.put(key,v);}
 private String cmd(OutputStream o,InputStream i,String s)throws Exception{o.write((s+"\\r").getBytes(StandardCharsets.US_ASCII));o.flush();StringBuilder b=new StringBuilder();long end=System.currentTimeMillis()+1800;while(System.currentTimeMillis()<end){while(i.available()>0){int c=i.read();if(c=='>')return b.toString().replace("\\r","").replace("\\n","").trim();if(c>=32)b.append((char)c);}Thread.sleep(15);}return b.toString();}
 public void stop(){active=false;try{if(socket!=null)socket.close();}catch(Exception ignored){}socket=null;}
}
