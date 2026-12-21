package com.white.anita;

import java.util.regex.Pattern;

final class WakeWords {
    private static final Pattern NAME=Pattern.compile("(?iu)^(?:hey +)?an[iıİ]ta(?:[.!?]+)?$");
    static boolean heard(String audio){
        return audio!=null&&audio.length()<=40&&NAME.matcher(audio.trim().replaceAll("\\s+"," ")).matches();
    }
}
