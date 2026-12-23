package com.white.anita;

import java.util.*;
import java.util.regex.*;

/** Ephemeral search data of one Live turn; handed to the card once and never stored. Main thread only. */
final class SearchTurn {
    static final class Source {final String title,url;Source(String t,String u){title=t;url=u;}}
    static final class Result {
        final String query,text,html;final List<Source> sources;final int turn;
        Result(String q,String t,String h,List<Source> s,int n){query=q;text=t;html=h;sources=s;turn=n;}
    }
    private String query="",html="";
    private final StringBuilder text=new StringBuilder();
    private final Map<String,Source> sources=new LinkedHashMap<>();
    private boolean overflow,suppressed;
    /** Unique across sessions, so a closed card cannot hide a later session's turn. */
    private static int turns;
    private int turn=++turns;

    void query(String value){if(value!=null&&!value.trim().isEmpty())query=cut(value.trim(),200);}
    void source(String title,String url){
        if(url==null||url.length()>4096||!url.startsWith("https://")||sources.size()>=5||sources.containsKey(url))return;
        sources.put(url,new Source(title==null||title.isEmpty()?"Kaynak":cut(title,80),url));
    }
    void suggestions(String value){if(value!=null&&!value.isEmpty()&&value.length()<=100000)html=value;}
    void spoken(String chunk){
        if(chunk==null||overflow)return;
        if(text.length()+chunk.length()>24000){overflow=true;return;}
        text.append(chunk);
    }
    /** No-op once the turn was taken, so a late prompt cannot hide the next search. */
    void suppress(){if(!html.isEmpty()||text.length()>0)suppressed=true;}
    /** The reply so far, without leading filler. Null unless Google searched for it and it is long enough for a card. */
    Result peek(){
        String value=withoutFiller(text.toString().trim());
        return suppressed||overflow||html.isEmpty()||value.length()<MIN_CARD?null
            :new Result(query,value,html,new ArrayList<>(sources.values()),turn);
    }
    private static final int MIN_CARD=60;
    private static final Pattern CLAUSE=Pattern.compile("^([^.!?…,:;]{1,60})[.!?…,:;]+\\s*");
    private static final Pattern FILLER=Pattern.compile("(?:(?:tabii|tabi|peki|tamam|elbette|hemen|şimdi|bir|buna|ona|sizin için|senin için) )*"
        +"(?:bakıyorum|bakayım|bakalım|kontrol ediyorum|kontrol edeyim|araştırıyorum|araştırayım|arıyorum|inceliyorum|saniye|dakika)"
        +"|tabii(?: ki)?|tabi|peki|tamam|elbette|hemen");
    /** Drops opening clauses such as "Hemen bakıyorum." that announce the answer instead of giving it. */
    private static String withoutFiller(String s){
        for(Matcher m=CLAUSE.matcher(s);m.find()&&FILLER.matcher(m.group(1).trim().toLowerCase(new Locale("tr","TR"))).matches();m=CLAUSE.matcher(s))
            s=s.substring(m.end());
        return s;
    }
    /** Call at turnComplete. */
    Result take(){Result result=peek();clear();return result;}
    void clear(){query="";html="";text.setLength(0);sources.clear();overflow=false;suppressed=false;turn=++turns;}
    private static String cut(String s,int max){return s.substring(0,Math.min(max,s.length()));}
}
