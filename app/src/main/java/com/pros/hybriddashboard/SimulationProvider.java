package com.pros.hybriddashboard;
import android.os.Handler; import android.os.Looper; import java.util.Random;
public class SimulationProvider {
 public interface Listener { void update(VehicleData d); }
 private final Handler h=new Handler(Looper.getMainLooper()); private final Random r=new Random();
 private Listener listener; private boolean active; private double speed=48,coolant=83;
 private final Runnable tick=new Runnable(){public void run(){if(!active)return;
 speed=Math.max(0,Math.min(105,speed+r.nextDouble()*8-4)); coolant=Math.max(78,Math.min(96,coolant+r.nextDouble()*.6-.2));
 VehicleData d=new VehicleData(VehicleData.Source.SIMULATED);
 d.put("speed",speed); d.put("rpm",900+speed*18+r.nextDouble()*250); d.put("coolant",coolant);
 d.put("load",Math.min(90,18+speed*.45+r.nextDouble()*12)); d.put("throttle",Math.min(100,20+speed*.35));
 d.put("voltage",13.9+r.nextDouble()*.35); d.put("fuel",58); d.put("fuelrate",speed<3?.4:1.1+speed*.035);
 if(listener!=null)listener.update(d); h.postDelayed(this,1500);}};
 public void start(Listener l){stop();listener=l;active=true;h.post(tick);}
 public void stop(){active=false;h.removeCallbacks(tick);}
}
