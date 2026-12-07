package com.pros.hybriddashboard;
import java.util.HashMap;
import java.util.Map;
public class VehicleData {
 public enum Source { STANDARD_OBD, TOYOTA_ENHANCED, DERIVED, SIMULATED }
 public final Map<String,Double> values=new HashMap<>();
 public final Source source;
 public final long timestamp=System.currentTimeMillis();
 public VehicleData(Source s){source=s;}
 public void put(String k,double v){values.put(k,v);}
 public Double get(String k){return values.get(k);}
}
