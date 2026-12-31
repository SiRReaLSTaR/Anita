package com.white.anita;

import java.net.URLEncoder;
import java.io.UnsupportedEncodingException;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/** Candidate only: parses explicit user speech; this class never reads location or opens apps. */
final class NavigationCommand {
    enum Kind { CURRENT, MAP, ROUTE, DESTINATION_REQUIRED }
    enum Mode { NONE, FOOT, CAR }
    final Kind kind;
    final String destination;
    final Mode mode;
    private NavigationCommand(Kind kind,String destination,Mode mode) {
        this.kind=kind; this.destination=destination; this.mode=mode;
    }
    private static String fold(String s) {
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT).replace('ı','i'),Normalizer.Form.NFD)
            .replaceAll("\\p{M}","").trim();
    }
    private static String trimDestination(String dest) {
        return dest.trim().replaceFirst("(?iu)['’](?:[ae]|[ny]?[aeıiuü]|y?[ıiuü]|n[ıiuü]|[ıiuü]n|n[ıiuü]n)$","")
            .replaceAll(" +"," ").trim();
    }
    private static NavigationCommand place(Kind kind,String target,Mode mode) {
        String dest=trimDestination(target);
        String normal=fold(dest);
        if(dest.length()<2||dest.length()>100||dest.split(" ").length>12||
           normal.matches("(?:nerede|ne|nedir|ne zaman|kim|bu|su|o|buraya|oraya|bana|bize|beni)")||
           normal.matches(".*\\b(?:gosterme|goturme|yapma|acma|nasil|nedir|mi|mu|diye|istedim|sordum|istemiyorum)\\b.*")||
           dest.matches(".*[\\p{Cntrl}<>].*"))return null;
        return new NavigationCommand(kind,dest,mode);
    }
    private static Matcher match(String pattern,String s) {return Pattern.compile(pattern,Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE).matcher(s);}
    static NavigationCommand parse(String raw) {
        if(raw==null||raw.length()>150||raw.matches(".*[\\p{Cntrl}<>].*"))return null;
        boolean addressed=match("^(?:hey +)?anita[\\s,.:!]+.*$",raw.trim()).matches();
        String s=raw.trim().replaceFirst("(?iu)^(?:hey +)?anita[\\s,.:!]+","").replaceFirst("[.!?]+$","").replaceAll(" +"," ").trim();
        if(s.isEmpty())return null;
        String f=fold(s);
        if(f.matches("(?:harita|haritalar|google harita(?:lar)?|google maps|(?:google )?harita(?:lar|yi|lari)? ac)"))
            return new NavigationCommand(Kind.CURRENT,"",Mode.NONE);
        if(f.matches("(?:su an |ben |benim )?(?:neredeyim|konum(?:um|umu)?(?: (?:goster|soyle|bildir))?|gps konum(?:um|umu)?(?: (?:goster|soyle|bildir))?|bulundugum (?:yeri|konumu) (?:goster|soyle|bildir))"))
            return new NavigationCommand(Kind.CURRENT,"",Mode.NONE);
        if(f.matches("(?:yol tarifi|rota(?: olustur)?|navigasyon(?: baslat)?)"))
            return new NavigationCommand(Kind.DESTINATION_REQUIRED,"",Mode.NONE);
        Mode mode=Mode.NONE;
        Matcher m=match("^(yaya|y[üu]r[üu]yerek|ara[çc]la|arabayla)\\s+(?:rotas[ıi]\\s+)?(.+)$",s);
        boolean prefixMode=false;
        if(m.matches()){
            mode=fold(m.group(1)).matches("yaya|yuruyerek")?Mode.FOOT:Mode.CAR;
            prefixMode=true;String rest=m.group(2);
            if(fold(s).startsWith("yaya rotasi ")||fold(s).startsWith("arac rotasi "))return place(Kind.ROUTE,rest,mode);
            s=rest;
        }else{
            m=match("^(ara[çc]) rotas[ıi]\\s+(.+)$",s);
            if(m.matches())return place(Kind.ROUTE,m.group(2),Mode.CAR);
        }
        m=match("^(.+?)\\s+(yaya|y[üu]r[üu]yerek|ara[çc]la|arabayla)\\s+(yol tarif[ıi](?: ver| g[öo]ster| a[çc])?|nas[ıi]l gider[ıi]m|rota(?:s[ıi])?)$",s);
        if(m.matches()){
            if(prefixMode)return null;
            mode=fold(m.group(2)).matches("yaya|yuruyerek")?Mode.FOOT:Mode.CAR;
            return place(Kind.ROUTE,m.group(1),mode);
        }
        m=match("^(?:bana )?(.+?)\\s+(?:yol tarif[ıi](?: ver| g[öo]ster| a[çc])?|nas[ıi]l gider[ıi]m|rota olu[şs]tur)$",s);
        if(m.matches())return place(Kind.ROUTE,m.group(1),mode);
        m=match("^yol tarif[ıi]\\s+(.+)$",s);
        if(m.matches())return place(Kind.ROUTE,m.group(1),mode);
        m=match("^beni\\s+(.+?)\\s+g[öo]t[üu]r$",s);
        if(m.matches())return place(Kind.ROUTE,m.group(1),mode);
        if(prefixMode)return null;
        m=match("^haritada\\s+(.+?)\\s+g[öo]ster$",s);
        if(m.matches())return place(Kind.MAP,m.group(1),Mode.NONE);
        m=match("^(.+?)\\s+haritada\\s+g[öo]ster$",s);
        if(m.matches())return place(Kind.MAP,m.group(1),Mode.NONE);
        m=match("^(.+?)\\s+haritas[ıi]n[ıi]\\s+(?:g[öo]ster|a[çc])$",s);
        if(m.matches())return place(Kind.MAP,m.group(1),Mode.NONE);
        m=match("^(.+?)\\s+nerede(?:dir)?$",s);
        if(addressed&&m.matches()&&!fold(m.group(1)).matches("(?:telefonum|tabletim|anahtarim|cantam|cuzdanim|kitabim|arabam|o|bu|su|anlam|bunun anlami)"))
            return place(Kind.MAP,m.group(1),Mode.NONE);
        return null;
    }
    /** Try the literal place first; only if there is no result try one Turkish suffix variant. */
    static String alternateDestination(String value){
        if(value==null)return "";
        String dest=value.trim();
        int split=dest.lastIndexOf(' ');
        String last=dest.substring(split+1);
        String stem=last.replaceFirst("(?iu)(?:s?[ıiuü]n[ea]|n[ea]|y[ea]|[ıi]n[ıi]|[uü]n[uü]|s[ıi]n[ıi]|s[uü]n[uü]|n[ıi]|n[uü]|y[ıi]|y[uü]|[ıiuüea])$","");
        return stem.length()>=3&&!stem.equals(last)?dest.substring(0,split+1)+stem:"";
    }
    private static String encode(String s) {
        try{return URLEncoder.encode(s,"UTF-8").replace("+","%20");}
        catch(UnsupportedEncodingException impossible){throw new AssertionError(impossible);}
    }
    /** External handoff from an explicit route/map request only. No user coordinates here. */
    String mapsUrl() {
        if(kind==Kind.MAP)return "https://www.google.com/maps/search/?api=1&query="+encode(destination);
        if(kind==Kind.CURRENT)return "https://www.google.com/maps/@?api=1&map_action=map";
        if(kind==Kind.DESTINATION_REQUIRED)return "https://www.google.com/maps/dir/?api=1";
        return "https://www.google.com/maps/dir/?api=1&destination="+encode(destination)
               +(mode==Mode.FOOT?"&travelmode=walking":mode==Mode.CAR?"&travelmode=driving":"");
    }
    @Override public String toString(){return kind+":"+destination+":"+mode;}
}
