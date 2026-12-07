package com.pros.hybriddashboard;
public class EfficiencyEngine {
 public Integer score(VehicleData d){
  double total=0,w=0; Double x;
  x=d.get("load"); if(x!=null){total+=(100-Math.max(0,x-45)*1.25)*.3;w+=.3;}
  x=d.get("fuelrate"); Double s=d.get("speed");
  if(x!=null&&s!=null&&s>5){double l100=x/s*100;total+=(100-Math.max(0,l100-4.5)*5)*.4;w+=.4;}
  x=d.get("coolant"); if(x!=null){total+=(x>=80&&x<=98?100:(x<80?80:45))*.15;w+=.15;}
  x=d.get("throttle");if(x!=null){total+=(100-Math.max(0,x-35)*1.1)*.15;w+=.15;}
  if(w<.55)return null;return (int)Math.max(0,Math.min(100,Math.round(total/w)));
 }
}
