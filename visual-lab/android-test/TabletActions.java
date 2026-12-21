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

    static final class Result {
        final boolean success;
        final String message;
        Result(boolean success,String message){this.success=success;this.message=message;}
    }

    static Result run(Context context,VoiceCommand command){
        if(command.kind==VoiceCommand.Kind.YOUTUBE_SEARCH)return youtube(context,command.text);
        String key=VoiceCommand.appKey(command.text),base=VoiceCommand.baseKey(command.text);
        PackageManager pm=context.getPackageManager();
        String[] known=null;
        String label=command.text;
        if(key.equals("youtube")||base.equals("youtube")||base.equals("yutub")||key.equals("yutub")){
            known=new String[]{YOUTUBE};label="YouTube";
        }else if(key.equals("instagram")||base.equals("instagram")){
            known=new String[]{INSTAGRAM};label="Instagram";
        }else if(key.equals("tiktok")||base.equals("tiktok")){
            known=new String[]{TIKTOK,TIKTOK_ALT,TIKTOK_LITE};label="TikTok";
        }else if(key.equals("tiktoklite")||base.equals("tiktoklite")){
            known=new String[]{TIKTOK_LITE};label="TikTok Lite";
        }
        if(known!=null){
            for(String pkg:known){
                Intent launch=pm.getLaunchIntentForPackage(pkg);
                if(launch!=null)return launch(context,launch,label+" açılıyor.");
            }
            return new Result(false,label+" tablette yüklü değil veya başlatılamıyor.");
        }
        Intent launcher=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps=pm.queryIntentActivities(launcher,0);
        Result exact=match(context,pm,apps,key);
        if(exact!=null)return exact;
        if(!base.equals(key)){
            Result inflected=match(context,pm,apps,base);
            if(inflected!=null)return inflected;
        }
        return new Result(false,"Bu uygulamayı bulamadım. Ana ekrandaki adıyla tekrar söyle.");
    }
    private static Result match(Context c,PackageManager pm,List<ResolveInfo> apps,String key){
        ResolveInfo hit=null;
        Set<String> matched=new HashSet<>();
        for(ResolveInfo item:apps){
            ActivityInfo a=item.activityInfo;
            if(a==null||!a.exported||!a.enabled||c.getPackageName().equals(a.packageName))continue;
            CharSequence label=item.loadLabel(pm);
            if(label==null||!VoiceCommand.key(label.toString()).equals(key))continue;
            matched.add(a.packageName);
            if(hit==null)hit=item;
        }
        if(hit==null)return null;
        if(matched.size()>1)return new Result(false,"Bu ad birden fazla uygulamada var; tam adını söyle.");
        Intent target=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(new ComponentName(hit.activityInfo.packageName,hit.activityInfo.name));
        return launch(c,target,hit.loadLabel(pm)+" açılıyor.");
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
