package com.pros.hybriddashboard;
import android.Manifest;import android.os.*;import android.widget.*;import android.content.pm.PackageManager;import androidx.appcompat.app.*;import androidx.core.content.ContextCompat;import androidx.activity.result.ActivityResultLauncher;import androidx.activity.result.contract.ActivityResultContracts;import java.util.*;
public class MainActivity extends AppCompatActivity{
 TextView connection,note,score,scoreDetail,health,forecast,tips;Map<String,TextView> tiles=new HashMap<>();SimulationProvider sim;ObdProvider obd;LocalStore store;boolean simulated=true;
 ActivityResultLauncher<String[]> permissions=registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),r->{boolean ok=true;for(Boolean b:r.values())ok&=Boolean.TRUE.equals(b);if(ok)connectObd();else toast("Bluetooth permission denied.");});
 @Override public void onCreate(Bundle b){super.onCreate(b);setContentView(R.layout.activity_main);bind();store=new LocalStore(this);
 findViewById(R.id.simulate).setOnClickListener(v->startSimulation());findViewById(R.id.connect).setOnClickListener(v->requestBluetooth());
 findViewById(R.id.history).setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Local history").setMessage(store.summary()).setPositiveButton("Close",null).show());startSimulation();}
 void bind(){connection=findViewById(R.id.connection);note=findViewById(R.id.modeNote);score=findViewById(R.id.score);scoreDetail=findViewById(R.id.scoreDetail);health=findViewById(R.id.health);forecast=findViewById(R.id.forecast);tips=findViewById(R.id.tips);
 for(String k:new String[]{"speed","rpm","coolant","load","throttle","voltage","fuel","fuelrate"})tiles.put(k,(TextView)findViewById(getResources().getIdentifier(k,"id",getPackageName())));}
 void startSimulation(){if(sim!=null)sim.stop();if(obd!=null)obd.stop();simulated=true;note.setText("SIMULATION: synthetic readings only; not measurements from your Prius.");sim=new SimulationProvider();sim.start(this::render);}
 void requestBluetooth(){if(Build.VERSION.SDK_INT>=31){List<String> p=new ArrayList<>();for(String s:new String[]{Manifest.permission.BLUETOOTH_CONNECT,Manifest.permission.BLUETOOTH_SCAN})if(ContextCompat.checkSelfPermission(this,s)!=PackageManager.PERMISSION_GRANTED)p.add(s);if(!p.isEmpty()){permissions.launch(p.toArray(new String[0]));return;}}connectObd();}
 void connectObd(){if(sim!=null)sim.stop();if(obd!=null)obd.stop();simulated=false;note.setText("LIVE GENERIC OBD-II: Toyota hybrid-specific values are not configured.");obd=new ObdProvider(this);obd.start(new ObdProvider.Listener(){public void update(VehicleData d){runOnUiThread(()->render(d));}public void error(String s){runOnUiThread(()->{connection.setText("CONNECTION ERROR");toast(s);});}});}
 void render(VehicleData d){connection.setText(d.source==VehicleData.Source.SIMULATED?"SIMULATION • synthetic data":"LIVE OBD-II • standard PIDs");
 for(String k:tiles.keySet()){Double v=d.get(k);String f=v==null?"N/A":String.format(Locale.US,k.equals("rpm")||k.equals("speed")?"%.0f":k.equals("voltage")||k.equals("fuelrate")?"%.2f":"%.1f",v);tiles.get(k).setText(f);}
 Integer sc=new EfficiencyEngine().score(d);score.setText(sc==null?"—":sc+"/100");scoreDetail.setText(sc==null?"Insufficient valid data for a score.":"Provisional generic indicator, not an official Toyota rating.");
 List<String> h=new ArrayList<>();Double c=d.get("coolant"),v=d.get("voltage");h.add(c==null?"Coolant: unavailable":c>=110?"CRITICAL: coolant temperature very high; stop safely.":c>103?"WARNING: coolant temperature elevated.":"Coolant temperature has no generic threshold alert.");
 h.add(v==null?"Control-module voltage: unavailable.":v<11.8?"Low control-module voltage; not a direct 12 V battery test.":"Control-module voltage has no immediate generic flag.");
 h.add("Traction-battery block health, inverter temperature and Toyota-specific DTCs are not available through these generic PIDs.");health.setText(bullets(h));
 forecast.setText(simulated?"Forecast disabled for simulated data.":"Forecast withheld until at least 60 minutes of stored live history and a validated model are available.");
 List<String> t=new ArrayList<>();if(c!=null&&c>103)t.add("Reduce load and stop safely if temperature continues rising.");if(d.get("load")!=null&&d.get("load")>80)t.add("High engine load: avoid unnecessary acceleration.");if(t.isEmpty())t.add("No immediate generic threshold alert in the available readings.");t.add("Confirm Toyota-specific hybrid telemetry before assessing traction-battery health.");tips.setText(bullets(t));store.save(d);}
 String bullets(List<String> a){StringBuilder b=new StringBuilder();for(String s:a)b.append("• ").append(s).append("\\n");return b.toString().trim();}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 @Override protected void onDestroy(){if(sim!=null)sim.stop();if(obd!=null)obd.stop();if(store!=null)store.close();super.onDestroy();}
}
