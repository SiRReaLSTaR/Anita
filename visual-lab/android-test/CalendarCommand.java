package com.white.anita;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Calendar phrases and the spoken answer. No Android here, so CalendarCommandFixtures can test it. */
final class CalendarCommand {
    enum Kind { READ, ADD, UNCLEAR }
    static final int MAX_SPOKEN=10;
    final Kind kind;
    final LocalDate from;
    final int days;
    final String title;
    final LocalDateTime start;
    private CalendarCommand(Kind kind,LocalDate from,int days,String title,LocalDateTime start){
        this.kind=kind;this.from=from;this.days=days;this.title=title;this.start=start;
    }

    private static final int FLAGS=Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE;
    private static Pattern of(String regex){return Pattern.compile(regex,FLAGS);}
    private static final String END="(?![\\p{L}\\d])",BEGIN="(?<![\\p{L}\\d])";
    private static final String[] DAYS={"pazartesi","salı","çarşamba","perşembe","cuma","cumartesi","pazar"};
    private static final String[] MONTHS={"ocak","şubat","mart","nisan","mayıs","haziran","temmuz","ağustos","eylül","ekim","kasım","aralık"};

    private static final Pattern WAKE=of("^(?:hey +)?anita[\\s,.:!]+");
    private static final String WHEN="(bug[üu]n|yar[ıi]n|bu hafta)",CALENDAR="takvim(?:im)?de",WHAT="(?:ne|neler) var(?: m[ıi])?";
    private static final Pattern READ=of("^(?:"+WHEN+" +"+CALENDAR+"|"+CALENDAR+" +"+WHEN+") +"+WHAT+"$");
    private static final Pattern[] ADD={
        of("^takvim(?:im)?e +ekle"+END+"[\\s,:]*(.*)$"),
        of("^(.*?)[\\s,:]*"+BEGIN+"takvim(?:im)?e +ekle$"),
        of("^takvim(?:im)?e +(.*?)[\\s,]+ekle$")};
    private static final Pattern DATE=of(BEGIN+"(?:(bug[üu]n)|(yar[ıi]n)|(pazartesi|sal[ıi]|[çc]ar[şs]amba|per[şs]embe|cumartesi|cuma|pazar)(?: +g[üu]n[üu])?|(\\d{1,2}) +("
        +String.join("|",MONTHS)+"))(?: *['’] *(?:de|da|te|ta|ye|ya))?"+END);
    private static final Pattern TIME=of(BEGIN+"(?:(sabah|ak[şs]am|[öo][ğg]leden sonra) +)?saat +(\\d{1,2})(?:[:. ](\\d{2}))?( +bu[çc]uk)?(?: *['’]? *(?:te|ta|de|da|ye|ya))?"+END);
    /** Words that would silently change the meaning of the time or the date if they stayed in the title. */
    private static final Pattern VAGUE=of(BEGIN+"(?:[çc]eyrek|kala|ge[çc]e|gece|haftaya|de[ğg]il)"+END);

    static CalendarCommand parse(String raw,LocalDateTime now){
        if(raw==null||raw.length()>200)return null;
        String s=WAKE.matcher(raw.trim()).replaceFirst("").replaceFirst("[.!?]+$","").trim().replaceAll("\\s+"," ");
        Matcher read=READ.matcher(s);
        if(read.matches()){
            String when=(read.group(1)!=null?read.group(1):read.group(2)).toLowerCase(java.util.Locale.ROOT);
            LocalDate today=now.toLocalDate();
            if(when.startsWith("bug"))return new CalendarCommand(Kind.READ,today,1,null,null);
            if(when.startsWith("yar"))return new CalendarCommand(Kind.READ,today.plusDays(1),1,null,null);
            return new CalendarCommand(Kind.READ,today,7,null,null);
        }
        for(Pattern p:ADD){
            Matcher add=p.matcher(s);
            if(add.matches())return add(add.group(1).trim(),now);
        }
        return null;
    }

    private static CalendarCommand add(String rest,LocalDateTime now){
        CalendarCommand unclear=new CalendarCommand(Kind.UNCLEAR,null,0,null,null);
        Matcher time=TIME.matcher(rest);
        if(!time.find())return unclear;
        int hour=Integer.parseInt(time.group(2)),minute=time.group(3)!=null?Integer.parseInt(time.group(3)):time.group(4)!=null?30:0;
        if(time.group(1)!=null&&!time.group(1).toLowerCase(java.util.Locale.ROOT).startsWith("sab")&&hour<12)hour+=12;
        if(hour>23||minute>59)return unclear;
        String left=rest.substring(0,time.start())+" "+rest.substring(time.end());
        Matcher date=DATE.matcher(left);
        if(!date.find())return unclear;
        LocalDate today=now.toLocalDate(),day;
        if(date.group(1)!=null)day=today;
        else if(date.group(2)!=null)day=today.plusDays(1);
        else if(date.group(3)!=null){
            int wanted=index(DAYS,date.group(3))+1;
            day=today.plusDays((wanted-today.getDayOfWeek().getValue()+7)%7);
            if(day.atTime(hour,minute).isBefore(now))day=day.plusWeeks(1);
        }else{
            try{day=LocalDate.of(today.getYear(),index(MONTHS,date.group(5))+1,Integer.parseInt(date.group(4)));}
            catch(DateTimeException e){return unclear;}
            if(day.isBefore(today))day=day.plusYears(1);
        }
        String title=left.substring(0,date.start())+" "+left.substring(date.end());
        if(DATE.matcher(title).find()||TIME.matcher(title).find()||VAGUE.matcher(title).find())return unclear;
        title=title.replaceAll("\\s+"," ").replaceAll("^[\\s,:.-]+|[\\s,:.-]+$","");
        return title.isEmpty()?unclear:new CalendarCommand(Kind.ADD,null,0,title,day.atTime(hour,minute));
    }

    /** Position of a spoken day or month name; speech recognition may drop the Turkish marks. */
    private static int index(String[] names,String said){
        for(int i=0;i<names.length;i++)if(plain(names[i]).equals(plain(said)))return i;
        throw new IllegalStateException(said);
    }
    private static String plain(String s){
        return java.text.Normalizer.normalize(s.toLowerCase(java.util.Locale.ROOT).replace('ı','i'),java.text.Normalizer.Form.NFD).replaceAll("\\p{M}","");
    }

    static final class Event {
        final LocalDate day;
        /** Minutes after midnight; negative for an all-day event. */
        final int minute;
        final String title;
        Event(LocalDate day,int minute,String title){this.day=day;this.minute=minute;this.title=title;}
    }

    /** Read aloud by Android's own voice; titles are only ever text here, never a command or a prompt. */
    static String speech(LocalDate from,int days,List<Event> events,LocalDate today){
        String range=days>1?"Önümüzdeki "+days+" günde":from.equals(today)?"Bugün":"Yarın";
        if(events.isEmpty())return range+" takviminde etkinlik yok.";
        StringBuilder all=new StringBuilder(range+" "+events.size()+" etkinlik var.");
        for(Event e:events.subList(0,Math.min(MAX_SPOKEN,events.size()))){
            String day=days>1?capital(DAYS[e.day.getDayOfWeek().getValue()-1])+" ":"";
            String time=e.minute<0?(days>1?"tüm gün":"Tüm gün"):String.format(java.util.Locale.ROOT,"%02d:%02d",e.minute/60,e.minute%60);
            String title=e.title==null||e.title.trim().isEmpty()?"başlıksız etkinlik":e.title.trim();
            all.append(' ').append(day).append(time).append(", ").append(title.replaceFirst("[.!?]+$","")).append('.');
        }
        if(events.size()>MAX_SPOKEN)all.append(" Ve ").append(events.size()-MAX_SPOKEN).append(" etkinlik daha.");
        return all.toString();
    }
    private static String capital(String s){return s.substring(0,1).toUpperCase(java.util.Locale.forLanguageTag("tr-TR"))+s.substring(1);}
}
