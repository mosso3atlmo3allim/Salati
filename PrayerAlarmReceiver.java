package com.salati.app;
import android.Manifest;import android.app.NotificationChannel;import android.app.NotificationManager;import android.app.PendingIntent;import android.content.BroadcastReceiver;import android.content.Context;import android.content.Intent;import android.os.Build;import java.util.Calendar;
public class PrayerAlarmReceiver extends BroadcastReceiver {
 private static final String CHANNEL="salati_prayer_times";
 @Override public void onReceive(Context c,Intent i){String name=i.getStringExtra("name");if(name==null)name="الصلاة";NotificationManager m=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(m==null)return;
 if(Build.VERSION.SDK_INT>=26){NotificationChannel ch=new NotificationChannel(CHANNEL,"تنبيهات الصلاة",NotificationManager.IMPORTANCE_HIGH);ch.setDescription("تذكير بدخول أوقات الصلاة");ch.enableVibration(true);m.createNotificationChannel(ch);}
 if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)return;
 Intent open=new Intent(c,MainActivity.class);PendingIntent pi=PendingIntent.getActivity(c,77,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 android.app.Notification.Builder b=Build.VERSION.SDK_INT>=26?new android.app.Notification.Builder(c,CHANNEL):new android.app.Notification.Builder(c);
 b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("حان وقت الصلاة").setContentText("حان الآن وقت صلاة "+name+" · صلاتي").setAutoCancel(true).setContentIntent(pi);m.notify(2000+i.getIntExtra("id",0),b.build());
 // Keep the selected prayer alert recurring at the same local wall-clock time.
 Calendar next=Calendar.getInstance();next.add(Calendar.DAY_OF_YEAR,1);
 Intent again=new Intent(c,PrayerAlarmReceiver.class);again.putExtra("name",name);again.putExtra("id",i.getIntExtra("id",0));
 PendingIntent alarm=PendingIntent.getBroadcast(c,1000+i.getIntExtra("id",0),again,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 android.app.AlarmManager am=(android.app.AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
 if(am!=null){if(Build.VERSION.SDK_INT>=23)am.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP,next.getTimeInMillis(),alarm);else am.set(android.app.AlarmManager.RTC_WAKEUP,next.getTimeInMillis(),alarm);}
 }}