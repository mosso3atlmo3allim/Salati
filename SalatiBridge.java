package com.salati.app;
import android.Manifest;import android.app.Activity;import android.content.pm.PackageManager;import android.os.Build;import android.webkit.JavascriptInterface;
public class SalatiBridge {
 private final Activity activity; public SalatiBridge(Activity a){activity=a;}
 @JavascriptInterface public void requestLocation(){activity.runOnUiThread(()->((MainActivity)activity).requestNativeLocation());}
 @JavascriptInterface public void startCompass(){activity.runOnUiThread(()->((MainActivity)activity).startCompass());}
 @JavascriptInterface public void requestNotificationPermission(){activity.runOnUiThread(()->{if(Build.VERSION.SDK_INT>=33&&activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)activity.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},42);});}
 @JavascriptInterface public void schedulePrayerNotifications(String json){PrayerScheduler.schedule(activity,json);}
 @JavascriptInterface public void cancelPrayerNotifications(){PrayerScheduler.cancel(activity);}
}