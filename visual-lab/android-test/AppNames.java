package com.white.anita;

import java.util.*;
import java.util.regex.Pattern;

final class AppNames {
    private static final Pattern APOSTROPHE=Pattern.compile("(?iu) *['’‘ʼ] *(?:y?[ıiuü]) *$");
    static List<String> keys(String spoken,boolean hasOpenVerb){
        LinkedHashSet<String> out=new LinkedHashSet<>();
        String raw=VoiceCommand.key(spoken);
        add(out,raw);
        String[] split=spoken.trim().split(" +");
        if(split.length==2&&VoiceCommand.key(split[0]).equals(VoiceCommand.key(split[1])))
            add(out,VoiceCommand.key(split[0]));
        if(hasOpenVerb){
            String clear=VoiceCommand.key(APOSTROPHE.matcher(spoken.replace('`','\'').replace('´','\'')).replaceFirst(""));
            add(out,clear);
            if(raw.matches(".{3,}y[iu]"))add(out,raw.substring(0,raw.length()-2));
            if(raw.matches(".{3,}[iu]"))add(out,raw.substring(0,raw.length()-1));
        }
        return new ArrayList<>(out);
    }

    private static void add(Set<String> all,String s){if(!s.isEmpty())all.add(s);}

    static String canonical(String s){
        switch(s){
            case "youtube": case "yutub": case "yutube": case "yutup": case "youtub":
            case "youtubeu": case "youtubei": case "yutubyu": case "yutubu": case "yutupu":
                return "youtube";
            case "tiktok": case "tiktoku": case "tiktoki": case "tiktoko": case "tiktak": case "tiktaku":
                return "tiktok";
            case "tiktoklite": return s;
            case "instagram": case "instigram": case "instagrami": case "instagramu": case "instigirami": case "instigrami": case "instagrama":
                return "instagram";
            case "opera": case "operayi": case "operai": return "opera";
            case "gemini": case "geminay": case "geminayi": case "geminayu":
            case "cemini": case "ceminay": case "ceminayi": case "ceminayu":
                return "gemini";
            default: return s;
        }
    }
}
