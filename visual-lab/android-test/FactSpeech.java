package com.white.anita;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Compares a complete factual reply with the model's spoken transcript. */
final class FactSpeech {
    private static final Locale TURKISH = new Locale("tr", "TR");
    private static final Pattern TOKEN = Pattern.compile("-?[0-9]+|\\p{L}+");
    private static final Pattern SEPARATOR = Pattern.compile("[\\s\\p{Zs}.,!?;:…()“”\"']*");
    private static final Pattern AMBIGUOUS = Pattern.compile("[0-9][.,:/][0-9]");
    private static final String[] ONES = {"", "bir", "iki", "üç", "dört", "beş", "altı", "yedi", "sekiz", "dokuz"};
    private static final String[] TENS = {"", "on", "yirmi", "otuz", "kırk", "elli", "altmış", "yetmiş", "seksen", "doksan"};
    private static final String[] SCALES = {"", "bin", "milyon", "milyar", "trilyon", "katrilyon", "kentilyon"};

    private FactSpeech() {}

    static boolean matches(String expected, String actual) {
        List<String> wanted = words(expected);
        return wanted != null && wanted.equals(words(actual));
    }

    private static List<String> words(String value) {
        if (value == null || value.length() > 4000) return null;
        value = Normalizer.normalize(value, Normalizer.Form.NFC).toLowerCase(TURKISH).replace('−', '-');
        if (AMBIGUOUS.matcher(value).find()) return null;

        List<String> words = new ArrayList<>();
        Matcher matcher = TOKEN.matcher(value);
        int end = 0;
        while (matcher.find()) {
            String gap = value.substring(end, matcher.start());
            if (!SEPARATOR.matcher(gap).matches() || (end > 0 && gap.isEmpty())) return null;
            String token = matcher.group();
            if (Character.isLetter(token.charAt(0))) words.add(token);
            else if (!appendInteger(words, token)) return null;
            end = matcher.end();
        }
        return words.isEmpty() || !SEPARATOR.matcher(value.substring(end)).matches() ? null : words;
    }

    private static boolean appendInteger(List<String> words, String token) {
        boolean negative = token.startsWith("-");
        String digits = negative ? token.substring(1) : token;
        if (digits.length() > 19 || (digits.startsWith("0") && (digits.length() > 1 || negative))) return false;
        if (negative) words.add("eksi");
        if (digits.equals("0")) {
            words.add("sıfır");
            return true;
        }

        int groupSize = (digits.length() - 1) % 3 + 1;
        for (int start = 0; start < digits.length(); groupSize = 3) {
            int end = start + groupSize;
            int group = Integer.parseInt(digits.substring(start, end));
            int scale = (digits.length() - end) / 3;
            if (group != 0) {
                if (group != 1 || scale != 1) appendGroup(words, group);
                if (scale > 0) words.add(SCALES[scale]);
            }
            start = end;
        }
        return true;
    }

    private static void appendGroup(List<String> words, int group) {
        int hundreds = group / 100;
        int tens = group / 10 % 10;
        int ones = group % 10;
        if (hundreds > 1) words.add(ONES[hundreds]);
        if (hundreds > 0) words.add("yüz");
        if (tens > 0) words.add(TENS[tens]);
        if (ones > 0) words.add(ONES[ones]);
    }
}
