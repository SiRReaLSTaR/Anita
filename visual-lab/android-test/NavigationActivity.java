package com.white.anita;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.ViewGroup;
import android.webkit.*;
import android.widget.EditText;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

/** Native, non-exported map screen. No Gemini calls, persistent GPS history or background fixes. */
public final class NavigationActivity extends Activity {
    private static final String HOME="https://appassets.androidplatform.net/navigation/";
    private static final String EXTRA="navigationCommand", TOKEN="navigationToken";
    private static final int PERMISSION=38;
    private static final String AGENT="ANITA-Android/0.4.62 (https://github.com/SiRReaLSTaR/Anita)";
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private static long lastRouteAt=-10000;
    private WebView web;
    private NavigationLocation location;
    private NavigationCommand command;
    private JSONObject destination;
    private String query="",mode="car";
    private boolean active,closed,loaded,begun,routeConsent,locationConsent;
    private int floatToken,requestSerial,routeTicket;
    private Runnable permissionAction, deadline;
    private Future<?> work;

    static boolean open(Context context,String text){return open(context,text,0);}
    static boolean open(Context context,String text,int token){
        if(NavigationCommand.parse(text)==null)return false;
        try{
            Intent i=new Intent(context,NavigationActivity.class).putExtra(EXTRA,text).putExtra(TOKEN,token);
            if(!(context instanceof Activity))i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(i);return true;
        }catch(ActivityNotFoundException|SecurityException ex){return false;}
    }
    @Override protected void onCreate(Bundle saved){
        super.onCreate(saved);
        command=NavigationCommand.parse(getIntent().getStringExtra(EXTRA));
        floatToken=getIntent().getIntExtra(TOKEN,0);
        if(command==null){finish();return;}
        mode=command.mode==NavigationCommand.Mode.FOOT?"foot":"car";
        location=new NavigationLocation(this);
        web=new WebView(this);
        WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);
        s.setGeolocationEnabled(false);s.setDomStorageEnabled(false);s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setUserAgentString(AGENT);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.setBackgroundColor(0xff0b1320);
        web.addJavascriptInterface(new Bridge(),"AnitaGeo");
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}
            @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
                String url=r.getUrl().toString();
                if(url.matches("https://tile\\.openstreetmap\\.org/[0-9]{1,2}/[0-9]{1,7}/[0-9]{1,7}\\.png")&&"GET".equals(r.getMethod()))return null;
                if(url.startsWith(HOME)&&"GET".equals(r.getMethod())){
                    String path=url.substring(HOME.length());
                    if(path.matches("(?:card\\.html|card\\.css|card\\.mjs|flight-controller\\.mjs|navigation-core\\.mjs|geo\\.js|route\\.js)")){
                        String mime=path.endsWith(".html")?"text/html":path.endsWith(".css")?"text/css":"application/javascript";
                        try{return new WebResourceResponse(mime,"UTF-8",getAssets().open("navigation/"+path));}catch(IOException ignored){}
                    }
                }
                return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
            }
            @Override public void onPageFinished(WebView v,String url){
                if(closed||loaded||!(HOME+"card.html").equals(url))return;loaded=true;
                if(active&&!begun){begun=true;begin();}
            }
            @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail detail){finish();return true;}
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public void onPermissionRequest(PermissionRequest r){r.deny();}
        });
        setContentView(web,new ViewGroup.LayoutParams(-1,-1));
        web.loadUrl(HOME+"card.html");
    }
    @Override protected void onStart(){super.onStart();active=true;if(floatToken!=0)AnitaFloat.navigationStarted(floatToken);if(loaded&&!begun){begun=true;begin();}}
    @Override protected void onStop(){
        active=false;cancel();if(floatToken!=0)AnitaFloat.navigationFinished(floatToken);
        // Activity never retains location after leaving the screen.
        if(!isFinishing()&&!isChangingConfigurations())finish();
        super.onStop();
    }
    @Override protected void onDestroy(){
        closed=true;cancel();worker.shutdownNow();
        if(floatToken!=0)AnitaFloat.navigationFinished(floatToken);
        if(web!=null){web.removeJavascriptInterface("AnitaGeo");web.destroy();web=null;}
        destination=null;query="";super.onDestroy();
    }
    private void cancel(){
        ++requestSerial;
        if(deadline!=null){main.removeCallbacks(deadline);deadline=null;}
        if(work!=null){work.cancel(true);work=null;}
        if(location!=null)location.cancel();permissionAction=null;
    }
    private boolean valid(){return active&&!closed&&!isFinishing();}
    private void script(String call){if(valid()&&loaded&&web!=null)web.evaluateJavascript("window.AnitaNavigationCard&&window.AnitaNavigationCard."+call,null);}
    private static String quote(String s){return JSONObject.quote(s==null?"":s);}
    private void error(String info){script("error("+quote(info)+")");}
    private void fallback(String info){script("fallback("+quote(query)+","+quote(info)+","+quote(mode)+")");}
    private void begin(){
        if(command.kind==NavigationCommand.Kind.CURRENT){currentLocation();return;}
        if(command.kind==NavigationCommand.Kind.DESTINATION_REQUIRED){
            final EditText input=new EditText(this);input.setSingleLine(true);input.setHint("Örn. Mersin Forum AVM");
            new AlertDialog.Builder(this).setTitle("Nereye gidelim?").setView(input).setNegativeButton("Vazgeç",(d,w)->finish())
                .setPositiveButton("Haritada bul",(d,w)->{String s=input.getText().toString().trim();if(s.length()<2||s.length()>100){error("Hedefi 2–100 karakterle belirt.");return;}query=s;findDestination(true);}).show();return;
        }
        query=command.destination;findDestination(command.kind==NavigationCommand.Kind.ROUTE);
    }
    private void task(Runnable action,Runnable timedOut){
        if(deadline!=null)main.removeCallbacks(deadline);
        if(work!=null)work.cancel(true);
        final int serial=++requestSerial;
        deadline=()->{if(serial==requestSerial&&valid()){requestSerial++;if(work!=null)work.cancel(true);timedOut.run();}};
        main.postDelayed(deadline,14500);
        work=worker.submit(action);
    }
    private void finishTask(int serial,Runnable action){
        main.post(()->{if(valid()&&serial==requestSerial){if(deadline!=null)main.removeCallbacks(deadline);deadline=null;action.run();}});
    }
    private void findDestination(boolean autoRoute){
        error("Hedef haritada aranıyor…");
        final String name=query;final int serial=requestSerial+1;
        task(()->{
            List<Address> found=Collections.emptyList();
            try{
                if(Geocoder.isPresent()){
                    Geocoder geocoder=new Geocoder(this,new Locale("tr","TR"));
                    List<Address> r=geocoder.getFromLocationName(name,5);
                    if((r==null||r.isEmpty())&&!Thread.currentThread().isInterrupted()){String alternate=NavigationCommand.alternateDestination(name);if(!alternate.isEmpty())r=geocoder.getFromLocationName(alternate,5);}
                    if(r!=null)found=r;
                }
            }catch(IOException|RuntimeException ignored){}
            ArrayList<Address> matches=new ArrayList<>();
            for(Address a:found)if(a.hasLatitude()&&a.hasLongitude()&&point(a.getLatitude(),a.getLongitude()))matches.add(a);
            finishTask(serial,()->{
                if(matches.isEmpty()){fallback("Cihazın adres servisi hedefi bulamadı. Google Haritalar’da ara.");return;}
                if(matches.size()==1){choose(matches.get(0),name,autoRoute);return;}
                String[] labels=new String[matches.size()];
                for(int i=0;i<labels.length;i++)labels[i]=label(matches.get(i),name);
                new AlertDialog.Builder(this).setTitle("Hangi konum?").setItems(labels,(dialog,index)->choose(matches.get(index),name,autoRoute))
                   .setNegativeButton("Vazgeç",(dialog,w)->fallback("Hedef seçilmedi.")).show();
            });
        },()->fallback("Adres araması zaman aşımına uğradı. Google Haritalar’da ara."));
    }
    private static boolean point(double lat,double lon){return Double.isFinite(lat)&&Double.isFinite(lon)&&Math.abs(lat)<=90&&Math.abs(lon)<=180;}
    private static String limit(String s,int n){return s==null?"":s.substring(0,Math.min(n,s.length()));}
    private static String label(Address a,String fallback){
        String addr=a.getAddressLine(0);if(addr!=null&&!addr.isEmpty())return limit(addr,220);
        return limit(a.getFeatureName()==null?fallback:a.getFeatureName(),160);
    }
    private static JSONObject place(double lat,double lon,String name,Address a){
        JSONObject p=new JSONObject();
        try{
            p.put("lat",lat).put("lon",lon).put("name",limit(name,120));
            if(a!=null){
                p.put("full",label(a,name)).put("city",limit(a.getAdminArea()==null?a.getLocality():a.getAdminArea(),100));
                p.put("country",limit(a.getCountryName(),100)).put("country_code",limit(a.getCountryCode(),3).toLowerCase(Locale.ROOT));
            }
        }catch(Exception ignored){}
        return p;
    }
    private void choose(Address a,String name,boolean autoRoute){
        if(!valid())return;
        destination=place(a.getLatitude(),a.getLongitude(),a.getFeatureName()==null?name:a.getFeatureName(),a);
        try{destination.put("mode",mode).put("autoRoute",autoRoute);}catch(Exception ignored){}
        script("setPlace("+destination.toString()+")");
    }
    private void currentLocation(){
        if(!locationConsent){
            new AlertDialog.Builder(this).setTitle("Cihaz konumu")
                .setMessage("Konum yalnız bu istek için alınır. Harita ve adresi göstermek için Android adres servisi ve OpenStreetMap kullanılır; cihaz konumu ANITA hafızasına ya da Gemini’ye gönderilmez. Harita sağlayıcısı harita bölgesini görebilir.")
                .setNegativeButton("Vazgeç",(d,w)->error("Konum alınmadı."))
                .setPositiveButton("Konumumu göster",(d,w)->{locationConsent=true;currentLocation();}).show();return;
        }
        withPermission(()->location.once((fix,err)->{
            if(!valid())return;if(fix==null){error(err);return;}
            final int serial=requestSerial+1;
            task(()->{
                Address addr=null;
                try{if(Geocoder.isPresent()){List<Address> a=new Geocoder(this,new Locale("tr","TR")).getFromLocation(fix.lat,fix.lon,1);if(a!=null&&!a.isEmpty())addr=a.get(0);}}catch(Exception ignored){}
                final Address address=addr;
                finishTask(serial,()->showCurrent(fix,address));
            },()->showCurrent(fix,null));
        }));
    }
    private void showCurrent(NavigationLocation.Fix f,Address address){
        JSONObject p=place(f.lat,f.lon,"Konumun",address);
        try{
            p.put("accuracy",f.accuracy).put("ageMs",Math.max(0,f.ageMs)).put("approximate",f.approximate);
            String desc=f.approximate?"Yaklaşık cihaz konumu":"Cihaz konumu";
            if(address!=null&&!f.approximate)desc+=" · "+label(address,"Konumun");
            else if(address!=null&&address.getAdminArea()!=null)desc+=" · "+address.getAdminArea();
            p.put("full",desc+" · doğruluk ±"+Math.round(f.accuracy)+" m");
        }catch(Exception ignored){}
        script("current("+p.toString()+")");
    }
    private void withPermission(Runnable action){
        if(!valid())return;
        if(location.allowed()){action.run();return;}
        permissionAction=action;
        requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},PERMISSION);
    }
    @Override public void onRequestPermissionsResult(int code,String[] names,int[] result){
        super.onRequestPermissionsResult(code,names,result);
        if(code!=PERMISSION)return;
        Runnable step=permissionAction;permissionAction=null;
        if(!valid()||step==null)return;
        if(location.allowed())step.run();
        else error("Konum izni verilmedi. Hedef haritada kalır; Google Haritalar’ı açabilirsin.");
    }
    private void requestRoute(int ticket,String selectedMode){
        if(!valid()||destination==null||ticket<1||!("foot".equals(selectedMode)||"car".equals(selectedMode)))return;
        routeTicket=ticket;mode=selectedMode;
        if(!routeConsent){
            new AlertDialog.Builder(this).setTitle("Yol tarifi")
                .setMessage("Yaya ve araç rotası FOSSGIS/OSRM üzerinden hesaplanır. Başlangıç ve hedef koordinatları bu servise gönderilir ve sağlayıcı sunucu kayıtlarına alabilir. İstersen yalnız Google Haritalar’da da açabilirsin.")
                .setPositiveButton("Rotayı hesapla",(d,w)->{routeConsent=true;requestRoute(ticket,selectedMode);})
                .setNegativeButton("Vazgeç",(d,w)->error("Rota hesaplanmadı. Google Haritalar’da açabilirsin.")).show();return;
        }
        withPermission(()->location.once((fix,err)->{
            if(!valid()||ticket!=routeTicket)return;
            if(fix==null){error(err);return;}if(fix.approximate){error("Yaya/araç rotası için kesin cihaz konumuna izin ver veya Google Haritalar’da aç.");return;}
            if(fix.accuracy>200){error("Başlangıç konumu yeterince kesin değil. Açık havada yeniden dene veya Google Haritalar’da aç.");return;}
            final double lat=destination.optDouble("lat",Double.NaN),lon=destination.optDouble("lon",Double.NaN);
            if(!point(lat,lon))return;
            final int serial=requestSerial+1;
            task(()->{
                String data=null;
                try{data=route(fix,lat,lon,selectedMode);}catch(Exception ignored){}
                final String response=data;
                finishTask(serial,()->{
                    if(ticket!=routeTicket)return;
                    if(response==null){error("Rota servisi yanıt vermedi. Google Haritalar’da açabilirsin.");return;}
                    JSONObject pos=new JSONObject();
                    try{
                        pos.put("lat",fix.lat).put("lon",fix.lon).put("accuracy",fix.accuracy).put("ageMs",fix.ageMs).put("approximate",fix.approximate);
                        // Validate JSON before building javascript; use a quoted string for untrusted provider text.
                        JSONObject obj=new JSONObject(response);
                        script("setRoute("+ticket+",JSON.parse("+quote(obj.toString())+"),"+quote(selectedMode)+","+pos.toString()+")");
                    }catch(Exception bad){error("Rota bilgisi işlenemedi.");}
                });
            },()->error("Rota zaman aşımına uğradı. Google Haritalar’da açabilirsin."));
        }));
    }
    private static String route(NavigationLocation.Fix start,double lat,double lon,String mode)throws IOException{
        synchronized(NavigationActivity.class){
            long now=SystemClock.elapsedRealtime();if(now-lastRouteAt<1100)throw new IOException("rate limit");lastRouteAt=now;
        }
        String path="foot".equals(mode)?"routed-foot/route/v1/foot":"routed-car/route/v1/driving";
        String u="https://routing.openstreetmap.de/"+path+"/"+start.lon+","+start.lat+";"+lon+","+lat+"?overview=full&geometries=geojson&steps=true";
        HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection();
        c.setInstanceFollowRedirects(false);c.setConnectTimeout(5000);c.setReadTimeout(9000);c.setRequestProperty("User-Agent",AGENT);
        try{
            if(c.getResponseCode()!=200)return null;
            ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[8192];
            try(InputStream stream=c.getInputStream()){int n;while((n=stream.read(buf))!=-1){if(Thread.currentThread().isInterrupted()||out.size()+n>2097152)throw new IOException("response too long");out.write(buf,0,n);}}
            return new String(out.toByteArray(),StandardCharsets.UTF_8);
        }finally{c.disconnect();}
    }
    private void openMaps(String selectedMode){
        if(!valid()||command.kind==NavigationCommand.Kind.CURRENT||query.isEmpty())return;
        String dest=query;
        if(destination!=null){double lat=destination.optDouble("lat",Double.NaN),lon=destination.optDouble("lon",Double.NaN);if(point(lat,lon))dest=lat+","+lon;}
        String travel="foot".equals(selectedMode)?"walking":"driving";
        Uri url=Uri.parse("https://www.google.com/maps/dir/").buildUpon().appendQueryParameter("api","1").appendQueryParameter("destination",dest).appendQueryParameter("travelmode",travel).appendQueryParameter("dir_action","navigate").build();
        Intent preferred=new Intent(Intent.ACTION_VIEW,url).setPackage("com.google.android.apps.maps");
        try{startActivity(preferred);finish();}
        catch(ActivityNotFoundException|SecurityException unavailable){
            try{startActivity(new Intent(Intent.ACTION_VIEW,url));finish();}
            catch(ActivityNotFoundException|SecurityException e){error("Google Haritalar veya tarayıcı bulunamadı.");}
        }
    }
    private void fixMap(){
        if(!valid())return;
        try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.openstreetmap.org/fixthemap")));finish();}
        catch(ActivityNotFoundException|SecurityException ignored){}
    }
    public final class Bridge {
        @JavascriptInterface public void route(int ticket,String mode){runOnUiThread(()->requestRoute(ticket,mode));}
        @JavascriptInterface public void openMaps(String mode){runOnUiThread(()->NavigationActivity.this.openMaps(mode));}
        @JavascriptInterface public void close(){runOnUiThread(()->finish());}
        @JavascriptInterface public void fixMap(){runOnUiThread(()->NavigationActivity.this.fixMap());}
    }
}
