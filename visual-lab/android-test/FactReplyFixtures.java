package com.white.anita;

final class FactReplyFixtures {
    private static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    public static void main(String[] args) {
        String expected = "Mersin bugün 25 derece.";
        FactReply first = new FactReply(expected, false);
        first.pcm(new byte[]{1,2});
        check(first.verified() == null);
        first.text("Mersin bugün 26 derece.");
        check(first.verified() == null);
        FactReply retry = new FactReply(expected, true);
        retry.text("Mersin bugün yir");
        retry.pcm(new byte[]{3,4});
        retry.text("mi beş derece.");
        retry.pcm(new byte[]{5,6});
        check(java.util.Arrays.equals(retry.verified(), new byte[]{3,4,5,6}));
        retry.pcm(new byte[960000]);
        check(retry.verified() == null);
        FactReply silent = new FactReply(expected, false);
        silent.text(expected);
        check(silent.verified() == null);
    }
}
