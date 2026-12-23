package com.white.anita;

import java.util.*;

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
    /** The reply so far. Null unless Google sent its search suggestions, which must accompany the result. */
    Result peek(){
        String value=text.toString().trim();
        return suppressed||overflow||html.isEmpty()||value.isEmpty()?null
            :new Result(query,value,html,new ArrayList<>(sources.values()),turn);
    }
    /** Call at turnComplete. */
    Result take(){Result result=peek();clear();return result;}
    void clear(){query="";html="";text.setLength(0);sources.clear();overflow=false;suppressed=false;turn=++turns;}
    private static String cut(String s,int max){return s.substring(0,Math.min(max,s.length()));}
}
