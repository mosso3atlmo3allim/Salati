package com.salati.app;
import android.app.AlarmManager;import android.app.PendingIntent;import android.content.Context;import android.content.Intent;import android.os.Build;import java.util.Calendar;import org.json.JSONArray;import org.json.JSONObject;
public class PrayerScheduler {
 static final String PREFS="salati_prayer_alerts",KEY="items";
 public static void schedule(Context c,String json){try{JSONArray a=new JSONArray(json);c.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit().putString(KEY,json).apply();AlarmManager m=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(m==null)return;
 for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);int id=x.optInt("id",i);long time=x.optLong("time",0);
 Calendar cal=Calendar.getInstance();cal.setTimeInMillis(time);
 Calendar next=Calendar.getInstance();next.set(Calendar.HOUR_OF_DAY,cal.get(Calendar.HOUR_OF_DAY));next.set(Calendar.MINUTE,cal.get(Calendar.MINUTE));next.set(Calendar.SECOND,0);next.set(Calendar.MILLISECOND,0);
 while(next.getTimeInMillis()<=System.currentTimeMillis())next.add(Calendar.DAY_OF_YEAR,1);
 time=next.getTimeInMillis();Intent in=new Intent(c,PrayerAlarmReceiver.class);in.putExtra("name",x.optString("name","الصلاة"));in.putExtra("id",id);PendingIntent pi=PendingIntent.getBroadcast(c,1000+id,in,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);if(Build.VERSION.SDK_INT>=23)m.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,time,pi);else m.set(AlarmManager.RTC_WAKEUP,time,pi);}
 }catch(Exception ignored){}}
 public static void cancel(Context c){try{AlarmManager m=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(m!=null){for(int id=0;id<6;id++){Intent in=new Intent(c,PrayerAlarmReceiver.class);PendingIntent pi=PendingIntent.getBroadcast(c,1000+id,in,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);m.cancel(pi);pi.cancel();}}c.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit().remove(KEY).apply();}catch(Exception ignored){}}
 public static void rescheduleSaved(Context c){String s=c.getSharedPreferences(PREFS,Context.MODE_PRIVATE).getString(KEY,null);if(s!=null)schedule(c,s);}
}