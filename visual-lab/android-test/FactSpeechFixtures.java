package com.white.anita;

final class FactSpeechFixtures {
    private static void check(boolean expected, String wanted, String actual) {
        if (FactSpeech.matches(wanted, actual) != expected)
            throw new AssertionError(wanted + " / " + actual);
    }

    public static void main(String[] args) {
        String rate = "Bir Amerikan doları 43 lira 25 kuruş.";
        check(true, rate, "Bir Amerikan doları kırk üç lira, yirmi beş kuruş!");
        check(true, "IĞDIR'DA −4 derece.", "Iğdır'da eksi dört derece");
        check(true, "Bursa sıfır derece", "Bursa 0 derece.");
        check(true, "1001001 lira", "bir milyon bin bir lira");
        check(true, "100101 lira", "yüz bin yüz bir lira");
        check(false, rate, "Bir Amerikan doları 44 lira 25 kuruş.");
        check(false, rate, "Bir Amerikan doları 43 lira 25 kuruş. 3");
        check(false, rate, "Bir Amerikan doları 43 dolar 25 kuruş.");
        check(false, "Iğdır eksi dört derece", "İzmir eksi dört derece");
        check(false, "Bursa dört derece", "Bursa -4 derece");
        check(false, "Bursa dört derece", "Bursa +4 derece");
        check(false, rate, "Bir Amerikan doları 43,25 lira.");
        check(false, "Değer 43.25", "Değer 43.25");
        check(false, "Bursa 05 derece", "Bursa 05 derece");
        check(false, "Bursa 4 derece", "Bursa 4°");
        check(false, "Bursa 4 derece", "Bursa 4derece");
        check(false, null, null);
        check(false, "", "…");
    }
}
