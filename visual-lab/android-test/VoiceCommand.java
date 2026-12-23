package com.white.anita;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

final class VoiceCommand {
    enum Kind { OPEN, NAME, APP_SEARCH }
    final Kind kind;
    final String text;
    /** For APP_SEARCH: youtube, instagram, tiktok or spotify; text is what to look for. */
    final String app;
    private VoiceCommand(Kind kind,String text){this(kind,text,null);}
    private VoiceCommand(Kind kind,String text,String app){this.kind=kind;this.text=text;this.app=app;}
    private static final int FLAGS=Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE;
    private static final Pattern WAKE=Pattern.compile("^(?:hey +)?anita[ ,:]+",FLAGS);
    /** App name (with speech-to-text spellings), words to look for, then a verb. Without a verb there is no search. */
    private static final Pattern SEARCH=Pattern.compile("^(you *tube|youtub|yutu(?:be|p|b)|instagram|instigram|tik *tok|tiktak|spotify|spotifay|spotifi|sipotify)"
        +"(?: *' *[dt][ae]n?| *[dt][ae]n?(?= ))? +(.+?) +(?:bul(?:ur m[uü]s[uü]n|abilir misin)?|ara(?:r m[ıi]s[ıi]n|yabilir misin)?|arat(?:[ıi]r m[ıi]s[ıi]n|abilir misin)?"
        +"|g[oö]ster(?:ir misin|ebilir misin)?|a[cç](?:ar m[ıi]s[ıi]n|abilir misin)?)(?: +l[uü]tfen)?$",FLAGS);
    /** Words that are not something to search for: "YouTube uygulamasını aç", "TikTok u aç". */
    private static final Pattern NOT_A_QUERY=Pattern.compile("^(?:(?:uygulamas[ıi](?:n[ıi]|nda)?|bir|bi|hemen|[sş]imdi|tekrar|yeniden|da|de|dan|den|y?[ıiuü]|n[ıiuü]n?)(?: +|$))+",FLAGS);
    private static final Pattern END_OPEN=Pattern.compile("^(.{1,80}?) +a[cç](?:ar m[ıi]s[ıi]n|abilir misin)?(?: +l[uü]tfen)?$",FLAGS);
    private static final Pattern START_OPEN=Pattern.compile("^a[cç] +(.{1,80}?)(?: +l[uü]tfen)?$",FLAGS);
    private static final Pattern APP_NAME=Pattern.compile("^[\\p{L}\\p{N}][\\p{L}\\p{N} +'&_.-]*$");
    /** Separate apps sold under the same brand: "TikTok Lite'ı aç" opens one, it does not search for "Lite". */
    private static final Pattern APP_VARIANT=Pattern.compile("^(?:lite|music|kids|studio)(?: *' *y?[ıiuü])?$",FLAGS);
    static VoiceCommand parse(String raw){
        if(raw==null||raw.length()>400)return null;
        boolean question=raw.trim().endsWith("?");
        String src=Normalizer.normalize(raw,Normalizer.Form.NFKC).replaceAll("[\\p{Z}\\s]+"," ").trim().replace('’','\'').replace('‘','\'').replace('ʼ','\'').replace('`','\'').replace('´','\'').replace('＇','\'').replaceAll("\\s+"," ").replaceAll("[.!?]+$","").trim();
        src=WAKE.matcher(src).replaceFirst("").replaceFirst("(?iu)^l[uü]tfen +","");
        Matcher m=SEARCH.matcher(src);
        if(m.matches()&&!APP_VARIANT.matcher(m.group(2).trim()).matches()){
            String q=NOT_A_QUERY.matcher(m.group(2).trim()).replaceFirst("").replaceFirst("(?iu)'(?:y?[ıiuü]|n[ıiuü]n?)$","").trim();
            if(q.length()>180)return null;
            if(!q.isEmpty())return new VoiceCommand(Kind.APP_SEARCH,q,appOf(m.group(1)));
        }
        m=END_OPEN.matcher(src);
        if(!m.matches())m=START_OPEN.matcher(src);
        if(!m.matches())return !question&&src.length()<=70&&APP_NAME.matcher(src).matches()?new VoiceCommand(Kind.NAME,src):null;
        String app=m.group(1).trim().replaceAll("[,;:]+$","").replaceAll("^[\\\"“”«»]+|[\\\"“”«»]+$","").trim().replaceFirst("(?iu) +uygulamas[ıi]n[ıi]$","");
        if(!APP_NAME.matcher(app).matches())return null;
        return new VoiceCommand(Kind.OPEN,app);
    }
    private static String appOf(String spoken){
        String k=key(spoken);
        return k.startsWith("y")?"youtube":k.startsWith("ins")?"instagram":k.startsWith("tik")?"tiktok":"spotify";
    }
    private static String lastSearch="";
    private static int nextTry;
    /** Saying the same search again moves on to the next candidate link; a new search starts over. */
    static int searchTry(String search){
        if(!search.equals(lastSearch)){lastSearch=search;nextTry=0;}
        return nextTry;
    }
    static void triedSearch(int index,int total){nextTry=(index+1)%total;}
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
