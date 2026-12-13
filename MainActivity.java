package com.salati.app;
import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Looper;
import android.os.Build;
import android.os.Bundle;
import android.webkit.GeolocationPermissions;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity implements SensorEventListener {
 private WebView webView; private GeolocationPermissions.Callback geoCallback; private String geoOrigin;
 private static final int LOCATION_REQUEST=41; private static final int NATIVE_LOCATION_REQUEST=43; private SensorManager sensorManager; private Sensor rotationSensor; private boolean compassActive=false; private LocationManager locationManager;
 @Override public void onCreate(Bundle state){super.onCreate(state);
  getWindow().setStatusBarColor(0xff083d31);getWindow().setNavigationBarColor(0xff083d31);
  sensorManager=(SensorManager)getSystemService(Context.SENSOR_SERVICE); locationManager=(LocationManager)getSystemService(Context.LOCATION_SERVICE);
  if(sensorManager!=null)rotationSensor=sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
  webView=new WebView(this);webView.setBackgroundColor(0xfff2f6f2);
  WebSettings s=webView.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(true);s.setAllowContentAccess(true);s.setGeolocationEnabled(true);
  webView.addJavascriptInterface(new SalatiBridge(this),"SalatiNative");webView.setWebViewClient(new WebViewClient());
  webView.setWebChromeClient(new WebChromeClient(){@Override public void onGeolocationPermissionsShowPrompt(String origin,GeolocationPermissions.Callback callback){
   if(hasLocationPermission())callback.invoke(origin,true,false);else{geoOrigin=origin;geoCallback=callback;if(Build.VERSION.SDK_INT>=23)requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},LOCATION_REQUEST);else callback.invoke(origin,false,false);}
  }});
  setContentView(webView);if(state==null)webView.loadUrl("file:///android_asset/index.html");else webView.restoreState(state);
 }
 private boolean hasLocationPermission(){return Build.VERSION.SDK_INT<23||checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED||checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED;}
 @Override public void onRequestPermissionsResult(int code,String[] p,int[] r){
  super.onRequestPermissionsResult(code,p,r);
  if(code==LOCATION_REQUEST&&geoCallback!=null){geoCallback.invoke(geoOrigin,hasLocationPermission(),false);geoCallback=null;geoOrigin=null;}
  if(code==NATIVE_LOCATION_REQUEST){if(hasLocationPermission())obtainNativeLocation();else runOnUiThread(()->{if(webView!=null)webView.evaluateJavascript("document.getElementById('error').textContent='لم تمنح صلاحية الموقع. اختر المدينة يدوياً.';",null);});}
 }
 void requestNativeLocation(){
  if(!hasLocationPermission()){if(Build.VERSION.SDK_INT>=23)requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},NATIVE_LOCATION_REQUEST);return;}
  obtainNativeLocation();
 }
 @SuppressWarnings("MissingPermission")
 private void obtainNativeLocation(){
  if(locationManager==null||!hasLocationPermission())return;
  try{
   Location best=null;
   for(String provider:locationManager.getProviders(true)){Location candidate=locationManager.getLastKnownLocation(provider);if(candidate!=null&&(best==null||candidate.getTime()>best.getTime()))best=candidate;}
   if(best!=null)sendNativeLocation(best);
   String provider=locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)?LocationManager.GPS_PROVIDER:LocationManager.NETWORK_PROVIDER;
   LocationListener listener=new LocationListener(){
    @Override public void onLocationChanged(Location location){sendNativeLocation(location);try{locationManager.removeUpdates(this);}catch(Exception ignored){}}
    @Override public void onProviderEnabled(String provider){}
    @Override public void onProviderDisabled(String provider){}
    @Override public void onStatusChanged(String provider,int status,android.os.Bundle extras){}
   };
   locationManager.requestSingleUpdate(provider,listener,Looper.getMainLooper());
  }catch(Exception e){runOnUiThread(()->{if(webView!=null)webView.evaluateJavascript("document.getElementById('error').textContent='تعذر تحديد الموقع. شغّل GPS أو اختر المدينة يدوياً.';",null);});}
 }
 private void sendNativeLocation(Location location){final double lat=location.getLatitude(),lon=location.getLongitude();runOnUiThread(()->{if(webView!=null)webView.evaluateJavascript("onNativeLocation("+lat+","+lon+");",null);});}
 void startCompass(){if(rotationSensor==null||sensorManager==null){runOnUiThread(()->webView.evaluateJavascript("alert('هذا الهاتف لا يحتوي على مستشعر اتجاه مناسب.');",null));return;}compassActive=true;sensorManager.registerListener(this,rotationSensor,SensorManager.SENSOR_DELAY_UI);}
 @Override public void onSensorChanged(SensorEvent e){if(!compassActive||webView==null)return;float[] r=new float[9],o=new float[3];SensorManager.getRotationMatrixFromVector(r,e.values);SensorManager.getOrientation(r,o);final float h=(float)((Math.toDegrees(o[0])+360.0)%360.0);runOnUiThread(()->{if(webView!=null)webView.evaluateJavascript("onNativeHeading("+h+");",null);});}
 @Override public void onAccuracyChanged(Sensor s,int a){}
 @Override protected void onPause(){super.onPause();if(sensorManager!=null)sensorManager.unregisterListener(this);}
 @Override protected void onResume(){super.onResume();if(compassActive&&sensorManager!=null&&rotationSensor!=null)sensorManager.registerListener(this,rotationSensor,SensorManager.SENSOR_DELAY_UI);}
 @Override public void onBackPressed(){if(webView!=null&&webView.canGoBack())webView.goBack();else super.onBackPressed();}
 @Override protected void onSaveInstanceState(Bundle out){if(webView!=null)webView.saveState(out);super.onSaveInstanceState(out);}
 @Override protected void onDestroy(){compassActive=false;if(sensorManager!=null)sensorManager.unregisterListener(this);if(webView!=null){webView.destroy();webView=null;}super.onDestroy();}
}