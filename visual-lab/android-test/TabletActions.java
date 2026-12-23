package com.white.anita;

import android.app.SearchManager;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import java.util.*;

final class TabletActions {
    private static final String YOUTUBE="com.google.android.youtube";
    private static final String INSTAGRAM="com.instagram.android";
    private static final String TIKTOK="com.zhiliaoapp.musically";
    private static final String TIKTOK_ALT="com.ss.android.ugc.trill";
    private static final String TIKTOK_LITE="com.zhiliaoapp.musically.go";
    private static final String SPOTIFY="com.spotify.music";

    static final class Result {
        final boolean success;
        final String message;
        Result(boolean success,String message){this.success=success;this.message=message;}
    }

    static final class App {
        final String label,pkg,activity;
        App(String label,String pkg,String activity){this.label=label;this.pkg=pkg;this.activity=activity;}
        @Override public String toString(){return label;}
    }

    static List<App> installed(Context context){
        PackageManager pm=context.getPackageManager();
        Intent launcher=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        Map<String,App> unique=new HashMap<>();
        for(ResolveInfo item:pm.queryIntentActivities(launcher,0)){
            ActivityInfo a=item.activityInfo;
            if(a==null||!a.exported||!a.enabled)continue;
            CharSequence label=item.loadLabel(pm);
            if(label==null||label.toString().trim().isEmpty())continue;
            App next=new App(label.toString(),a.packageName,a.name);
            String slot=a.packageName+"|"+VoiceCommand.key(next.label);
            App earlier=unique.get(slot);
            if(earlier==null||next.activity.compareTo(earlier.activity)<0)unique.put(slot,next);
        }
        List<App> apps=new ArrayList<>(unique.values());
        java.text.Collator order=java.text.Collator.getInstance(Locale.forLanguageTag("tr-TR"));
        apps.sort((l,r)->{
            int compare=order.compare(l.label,r.label);
            return compare==0?l.pkg.compareTo(r.pkg):compare;
        });
        return apps;
    }

    static Result open(Context c,App app){
        Intent target=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(new ComponentName(app.pkg,app.activity));
        return launch(c,target,app.label+" açılıyor.");
    }

    static Result run(Context context,VoiceCommand command){
        List<App> installed=installed(context);
        if(command.kind==VoiceCommand.Kind.APP_SEARCH){
            // "YouTube Music aç" names another app; it is not a search for "Music".
            String whole=VoiceCommand.key(command.app+command.text);
            Result named=match(context,installed,whole);
            if(named!=null)return named;
            return search(context,installed,command.app,command.text);
        }
        boolean explicit=command.kind==VoiceCommand.Kind.OPEN;
        List<String> keys=AppNames.keys(command.text,explicit);
        // The spoken exact label wins; suffix removal and named aliases never override it.
        for(String key:keys){
            Result hit=match(context,installed,key);
            if(hit!=null)return hit;
        }
        for(String key:keys){
            String canonical=AppNames.canonical(key);
            String[] ids=knownPackages(canonical);
            if(ids!=null){
                for(String pkg:ids){
                    Intent launch=context.getPackageManager().getLaunchIntentForPackage(pkg);
                    if(launch!=null)return launch(context,launch,"Uygulama açılıyor.");
                }
            }
            if(!canonical.equals(key)){
                Result hit=match(context,installed,canonical);
                if(hit!=null)return hit;
            }
        }
        return explicit?new Result(false,"“"+command.text+"” eşleşmedi. ANITA’daki Uygulamalar listesine bak."):null;
    }

    private static String[] knownPackages(String name){
        switch(name){
            case "youtube": return new String[]{YOUTUBE};
            case "instagram": return new String[]{INSTAGRAM};
            case "tiktok": return new String[]{TIKTOK,TIKTOK_ALT,TIKTOK_LITE};
            case "tiktoklite": return new String[]{TIKTOK_LITE};
            case "gemini": return new String[]{"com.google.android.apps.bard"};
            case "spotify": return new String[]{SPOTIFY};
            default: return null;
        }
    }

    private static Result match(Context c,List<App> apps,String key){
        App hit=null;
        for(App app:apps){
            if(!VoiceCommand.key(app.label).equals(key))continue;
            if(hit!=null&&!hit.pkg.equals(app.pkg))
                return new Result(false,"Bu ad birden fazla uygulamada var. Uygulamalar listesinden seç.");
            hit=app;
        }
        return hit==null?null:open(c,hit);
    }

    /** Spotify: the app, else the browser. TikTok and Instagram: see insideApp. */
    private static Result search(Context c,List<App> installed,String app,String query){
        if(app.equals("youtube"))return youtube(c,query);
        Uri.Builder web=new Uri.Builder().scheme("https");
        String name;String[] packages;Uri inApp=null;
        switch(app){
            case "spotify":
                name="Spotify";packages=new String[]{SPOTIFY};inApp=Uri.parse("spotify:search:"+Uri.encode(query));
                web.authority("open.spotify.com").appendPath("search").appendPath(query);break;
            case "tiktok":
                name="TikTok";packages=new String[]{TIKTOK,TIKTOK_ALT,TIKTOK_LITE};
                web.authority("www.tiktok.com").appendPath("search").appendQueryParameter("q",query);break;
            default:
                name="Instagram";packages=new String[]{INSTAGRAM};
                web.authority("www.instagram.com").appendPath("explore").appendPath("search").appendEncodedPath("keyword/").appendQueryParameter("q",query);
        }
        Uri page=web.build();
        if(!app.equals("spotify")){
            Result inside=insideApp(c,installed,app,name,packages,query,page);
            if(inside!=null)return inside;
        }
        for(String pkg:packages)
            if(start(c,new Intent(Intent.ACTION_VIEW,inApp!=null?inApp:page).setPackage(pkg)))return new Result(true,name+" araması açılıyor.");
        if(start(c,new Intent(Intent.ACTION_VIEW,page).addCategory(Intent.CATEGORY_BROWSABLE)))return new Result(true,name+" sonuçları bağlantısı açılıyor.");
        return new Result(false,name+" sonuçlarını açamadım.");
    }
    /** Null only when the app is not installed: an installed app never sends the search to the browser. */
    private static Result insideApp(Context c,List<App> installed,String app,String name,String[] packages,String query,Uri page){
        String message=name+" açılıyor. Arama gelmezse “"+query+"” yaz.";
        for(String pkg:packages){
            Intent home=c.getPackageManager().getLaunchIntentForPackage(pkg);
            if(home==null)continue;
            List<Intent> tries=new ArrayList<>();
            tries.add(new Intent(Intent.ACTION_SEARCH).putExtra(SearchManager.QUERY,query));
            tries.add(new Intent(Intent.ACTION_VIEW,page));
            // shortcut: no documented search link exists for either app, so these are untested guesses; drop what the tablet disproves.
            if(app.equals("tiktok")){
                for(String scheme:new String[]{"snssdk1233","snssdk1180"})
                    tries.add(new Intent(Intent.ACTION_VIEW,new Uri.Builder().scheme(scheme).authority("search").appendQueryParameter("keyword",query).build()));
            }else if(query.matches("[\\p{L}\\p{N}_]+")){
                tries.add(new Intent(Intent.ACTION_VIEW,new Uri.Builder().scheme("instagram").authority("tag").appendQueryParameter("name",query).build()));
            }
            for(Intent intent:tries)if(start(c,intent.setPackage(pkg)))return new Result(true,message);
            return launch(c,home,message);
        }
        // A build under another package name: open it by its label.
        return match(c,installed,app);
    }
    private static Result youtube(Context c,String query){
        PackageManager pm=c.getPackageManager();
        Intent nativeSearch=new Intent(Intent.ACTION_SEARCH)
            .setPackage(YOUTUBE).putExtra(SearchManager.QUERY,query);
        ResolveInfo resolved=pm.resolveActivity(nativeSearch,0);
        if(resolved!=null&&resolved.activityInfo!=null&&resolved.activityInfo.exported
            &&YOUTUBE.equals(resolved.activityInfo.packageName)&&start(c,nativeSearch))
            return new Result(true,"YouTube araması açılıyor.");
        Uri results=new Uri.Builder().scheme("https").authority("www.youtube.com").appendPath("results")
            .appendQueryParameter("search_query",query).build();
        Intent view=new Intent(Intent.ACTION_VIEW,results).addCategory(Intent.CATEGORY_BROWSABLE);
        if(start(c,new Intent(view).setPackage(YOUTUBE)))return new Result(true,"YouTube araması açılıyor.");
        if(start(c,view))return new Result(true,"YouTube sonuçları bağlantısı açılıyor.");
        return new Result(false,"YouTube sonuçlarını açamadım.");
    }
    private static Result launch(Context context,Intent intent,String ok){
        return start(context,intent)?new Result(true,ok):new Result(false,"Android uygulamayı açamadı.");
    }
    private static boolean start(Context c,Intent intent){
        try{c.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));return true;}
        catch(ActivityNotFoundException|SecurityException e){return false;}
    }
}
