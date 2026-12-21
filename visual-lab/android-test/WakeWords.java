package com.white.anita;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class WakeWords {
    private static final Pattern PREFIX=Pattern.compile("(?iu)^(?:hey +)?an[iıİ]ta(?=$|[\\p{Z}\\p{P}])(?:[\\p{Z}\\p{P}]+)?(.*)$");
    // Null means not a wake phrase; empty means wait for the next spoken turn.
    static String command(String audio){
        if(audio==null||audio.length()>400)return null;
        if(audio.trim().matches("(?iu)^(?:hey +)?an[iıİ]ta['’][\\p{L}].*"))return null;
        Matcher m=PREFIX.matcher(audio.trim().replaceAll("\\s+"," "));
        return m.matches()?m.group(1).trim():null;
    }
}
