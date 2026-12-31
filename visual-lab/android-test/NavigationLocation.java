package com.white.anita;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

/**
 * Android adapter candidate. Call only from a visible Activity after an explicit
 * location/route request; cancel on stop and map close. No storage, network,
 * background location tracking, or Gemini access. Not yet Android-compiled.
 */
final class NavigationLocation {
    interface Reply {void complete(Fix fix,String error);}
    static final class Fix {
        final double lat,lon; final float accuracy; final long ageMs; final boolean approximate;
        Fix(Location l,boolean approximate) {
            lat=l.getLatitude();lon=l.getLongitude();accuracy=l.getAccuracy();
            ageMs=(SystemClock.elapsedRealtimeNanos()-l.getElapsedRealtimeNanos())/1000000L;
            this.approximate=approximate;
        }
        boolean valid(){return Double.isFinite(lat)&&Double.isFinite(lon)&&Math.abs(lat)<=90&&Math.abs(lon)<=180
            &&Float.isFinite(accuracy)&&accuracy>=0&&ageMs>=0&&ageMs<=120000;}
    }
    private final Activity activity;
    private final Handler main=new Handler(Looper.getMainLooper());
    private CancellationSignal pending;
    private Runnable timeout;
    private int generation;
    private boolean finished=true;
    NavigationLocation(Activity activity){this.activity=activity;}
    boolean fine(){return activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED;}
    boolean allowed(){return fine()||activity.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED;}
    void cancel(){
        ++generation;finished=true;
        if(timeout!=null){main.removeCallbacks(timeout);timeout=null;}
        if(pending!=null){pending.cancel();pending=null;}
    }
    void once(Reply reply){
        cancel();
        if(!allowed()){reply.complete(null,"Konum izni verilmedi.");return;}
        if(Build.VERSION.SDK_INT<30){reply.complete(null,"Bu Android sürümünde cihaz konumunu Haritalar'dan aç.");return;}
        LocationManager manager=(LocationManager)activity.getSystemService(Context.LOCATION_SERVICE);
        if(manager==null||!manager.isLocationEnabled()){reply.complete(null,"Cihazın konum servisi kapalı.");return;}
        String provider=null;
        try{
            if(Build.VERSION.SDK_INT>=31&&manager.hasProvider(LocationManager.FUSED_PROVIDER)&&manager.isProviderEnabled(LocationManager.FUSED_PROVIDER))
                provider=LocationManager.FUSED_PROVIDER;
            else if(fine()&&manager.isProviderEnabled(LocationManager.GPS_PROVIDER))provider=LocationManager.GPS_PROVIDER;
            else if(manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER))provider=LocationManager.NETWORK_PROVIDER;
        }catch(RuntimeException ignored){}
        if(provider==null){reply.complete(null,"Bu cihazda kullanılabilir konum sağlayıcısı yok.");return;}
        int token=generation;finished=false;pending=new CancellationSignal();
        timeout=()->result(token,reply,null,"Konum zaman aşımı. GPS açık mı kontrol et.");
        main.postDelayed(timeout,12000);
        try{
            manager.getCurrentLocation(provider,pending,activity.getMainExecutor(),location->{
                Fix f=location==null||!location.hasAccuracy()?null:new Fix(location,!fine());
                if(f!=null&&f.valid())result(token,reply,f,null);
                else result(token,reply,null,"Güncel cihaz konumu alınamadı.");
            });
        }catch(RuntimeException error){result(token,reply,null,"Konum alınamadı; izni ve cihaz ayarlarını kontrol et.");}
    }
    private void result(int token,Reply reply,Fix fix,String error){
        if(generation!=token||finished)return;
        cancel();reply.complete(fix,error);
    }
}
