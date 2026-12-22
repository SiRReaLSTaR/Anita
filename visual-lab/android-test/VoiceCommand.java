package com.white.anita;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

final class VoiceCommand {
    enum Kind { OPEN, NAME, YOUTUBE_SEARCH }
    final Kind kind;
    final String text;
    private VoiceCommand(Kind kind,String text){this.kind=kind;this.text=text;}
    private static final int FLAGS=Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE;
    private static final Pattern WAKE=Pattern.compile("^(?:hey +)?anita[ ,:]+",FLAGS);
    private static final Pattern YOUTUBE=Pattern.compile("^you *tube(?: *' *| *)[dt][ae]n? +(.+?) +(?:bul(?:ur musun)?|ara(?:r m[ıi]s[ıi]n)?|arat(?:[ıi]r m[ıi]s[ıi]n)?|bulabilir misin|arayabilir misin|g[oö]ster|a[cç])(?: +l[uü]tfen)?$",FLAGS);
    private static final Pattern END_OPEN=Pattern.compile("^(.{1,80}?) +a[cç](?:ar m[ıi]s[ıi]n|abilir misin)?(?: +l[uü]tfen)?$",FLAGS);
    private static final Pattern START_OPEN=Pattern.compile("^a[cç] +(.{1,80}?)(?: +l[uü]tfen)?$",FLAGS);
    private static final Pattern APP_NAME=Pattern.compile("^[\\p{L}\\p{N}][\\p{L}\\p{N} +'&_.-]*$");
    static VoiceCommand parse(String raw){
        if(raw==null||raw.length()>400)return null;
        boolean question=raw.trim().endsWith("?");
        String src=Normalizer.normalize(raw,Normalizer.Form.NFKC).replaceAll("[\\p{Z}\\s]+"," ").trim().replace('’','\'').replace('‘','\'').replace('ʼ','\'').replace('`','\'').replace('´','\'').replace('＇','\'').replaceAll("\\s+"," ").replaceAll("[.!?]+$","").trim();
        src=WAKE.matcher(src).replaceFirst("").replaceFirst("(?iu)^l[uü]tfen +","");
        Matcher m=YOUTUBE.matcher(src);
        if(m.matches()){
            String q=m.group(1).trim();
            return q.length()>180?null:new VoiceCommand(Kind.YOUTUBE_SEARCH,q);
        }
        m=END_OPEN.matcher(src);
        if(!m.matches())m=START_OPEN.matcher(src);
        if(!m.matches())return !question&&src.length()<=70&&APP_NAME.matcher(src).matches()?new VoiceCommand(Kind.NAME,src):null;
        String app=m.group(1).trim().replaceAll("[,;:]+$","").replaceAll("^[\\\"“”«»]+|[\\\"“”«»]+$","").trim().replaceFirst("(?iu) +uygulamas[ıi]n[ıi]$","");
        if(!APP_NAME.matcher(app).matches())return null;
        return new VoiceCommand(Kind.OPEN,app);
    }
    static String key(String name){
        return Normalizer.normalize(name.toLowerCase(Locale.ROOT).replace('ı','i'),Normalizer.Form.NFD)
            .replaceAll("\\p{M}","").replaceAll("[^\\p{L}\\p{N}]","");
    }
    static String appKey(String uttered){
        return key(uttered.replaceFirst("(?iu) *' *(?:[ıiuü]|y[ıiuü])$",""));
    }
    static String baseKey(String name){
        String k=appKey(name);
        if(k.length()>3&&k.matches(".*[iu]$"))return k.substring(0,k.length()-1);
        return k;
    }
}
