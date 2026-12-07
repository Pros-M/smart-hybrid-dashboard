package com.pros.hybriddashboard;
import android.content.*;import android.database.*;import android.database.sqlite.*;
public class LocalStore extends SQLiteOpenHelper{
 public LocalStore(Context c){super(c,"hybrid_dashboard.db",null,1);}
 public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE readings(id INTEGER PRIMARY KEY, metric TEXT, value REAL, source TEXT, time INTEGER)");}
 public void onUpgrade(SQLiteDatabase d,int a,int b){}
 public void save(VehicleData data){SQLiteDatabase db=getWritableDatabase();ContentValues c=new ContentValues();for(String k:data.values.keySet()){c.clear();c.put("metric",k);c.put("value",data.get(k));c.put("source",data.source.name());c.put("time",data.timestamp);db.insert("readings",null,c);}}
 public String summary(){Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*),MIN(time),MAX(time) FROM readings",null);try{c.moveToFirst();return "Saved readings: "+c.getInt(0)+"\\nFirst: "+(c.getLong(1)==0?"—":new java.util.Date(c.getLong(1)))+"\\nLatest: "+(c.getLong(2)==0?"—":new java.util.Date(c.getLong(2)));}finally{c.close();}}
}
