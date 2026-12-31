package com.white.anita;

import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.provider.CalendarContract.Events;
import android.provider.CalendarContract.Instances;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/** Reads the tablet calendar. It never writes: a new event is only a filled form the user saves. */
final class CalendarAccess {
    static final String PERMISSION=android.Manifest.permission.READ_CALENDAR;
    static final class Reply {
        final String text;
        /** Calendar content: speak it, never show it in a toast, a log, the page or a prompt. */
        final boolean secret;
        Reply(String text,boolean secret){this.text=text;this.secret=secret;}
    }
    static boolean allowed(Context c){return c.checkSelfPermission(PERMISSION)==PackageManager.PERMISSION_GRANTED;}

    static Reply run(Context c,CalendarCommand command){
        switch(command.kind){
            case ADD: return open(c,command);
            case READ:
                if(!allowed(c))return new Reply("Takvim izni gerekiyor. İzni verdikten sonra tekrar söyle.",false);
                try{
                    List<CalendarCommand.Event> events=events(c,command.from,command.days);
                    if(events!=null)return new Reply(CalendarCommand.speech(command.from,command.days,events,LocalDate.now()),true);
                }catch(RuntimeException ignored){}
                return new Reply("Takvimi okuyamadım.",false);
            default: return new Reply("Tarihi ve saati anlayamadım. Örneğin: takvime ekle, yarın saat 15 dişçi.",false);
        }
    }

    static int countToday(Context c){
        if(!allowed(c))return -1;
        long day=LocalDate.now().toEpochDay()+2440588;
        Uri.Builder uri=Instances.CONTENT_BY_DAY_URI.buildUpon();ContentUris.appendId(uri,day);ContentUris.appendId(uri,day);
        try(Cursor rows=c.getContentResolver().query(uri.build(),new String[]{Instances._ID},Instances.VISIBLE+"=1",null,null)){return rows==null?-1:rows.getCount();}
        catch(RuntimeException e){return -1;}
    }
    static List<CalendarCommand.Event> todayPreview(Context c){
        if(!allowed(c))return java.util.Collections.emptyList();
        try{List<CalendarCommand.Event> result=events(c,LocalDate.now(),1);return result==null?java.util.Collections.emptyList():new ArrayList<>(result.subList(0,Math.min(3,result.size())));}
        catch(RuntimeException e){return java.util.Collections.emptyList();}
    }
    private static List<CalendarCommand.Event> events(Context c,LocalDate from,int days){
        // Julian days keep all-day events on their own date in every time zone.
        long first=from.toEpochDay()+2440588,last=first+days-1;
        Uri.Builder uri=Instances.CONTENT_BY_DAY_URI.buildUpon();
        ContentUris.appendId(uri,first);ContentUris.appendId(uri,last);
        try(Cursor rows=c.getContentResolver().query(uri.build(),
                new String[]{Instances.START_DAY,Instances.START_MINUTE,Instances.ALL_DAY,Instances.TITLE},
                Instances.VISIBLE+"=1",null,Instances.START_DAY+","+Instances.ALL_DAY+" DESC,"+Instances.START_MINUTE)){
            if(rows==null)return null;
            List<CalendarCommand.Event> events=new ArrayList<>();
            while(rows.moveToNext()){
                // An event that began earlier is listed on the first day asked, as all day.
                boolean running=rows.getLong(0)<first;
                events.add(new CalendarCommand.Event(LocalDate.ofEpochDay(Math.max(rows.getLong(0),first)-2440588),
                    running||rows.getInt(2)!=0?-1:rows.getInt(1),rows.getString(3)));
            }
            return events;
        }
    }

    private static Reply open(Context c,CalendarCommand command){
        LocalDateTime start=command.start;
        long begin=start.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        try{
            c.startActivity(new Intent(Intent.ACTION_INSERT,Events.CONTENT_URI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra(Events.TITLE,command.title)
                .putExtra(android.provider.CalendarContract.EXTRA_EVENT_BEGIN_TIME,begin)
                .putExtra(android.provider.CalendarContract.EXTRA_EVENT_END_TIME,begin+3600000L));
        }catch(RuntimeException e){return new Reply("Takvim uygulaması açılamadı.",false);}
        return new Reply("Takvim formunu açtım. Kontrol edip Kaydet’e sen bas.",false);
    }
}
