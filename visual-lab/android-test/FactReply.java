package com.white.anita;

import java.io.ByteArrayOutputStream;

/** One Gemini readout. Never release partial PCM or a transcript from another attempt. */
final class FactReply {
    final String expected;
    final boolean retry;
    private final ByteArrayOutputStream audio = new ByteArrayOutputStream();
    private final StringBuilder transcript = new StringBuilder();
    private boolean invalid;

    FactReply(String expected, boolean retry) {
        this.expected = expected;
        this.retry = retry;
    }

    void text(String part) {
        if (transcript.length() + part.length() > 1024) invalid = true;
        if (!invalid) transcript.append(part);
    }

    void pcm(byte[] part) {
        // 20 seconds of 24 kHz mono PCM16.
        if (part.length > 960000 - audio.size()) invalid = true;
        if (!invalid) audio.write(part, 0, part.length);
    }

    byte[] verified() {
        if (invalid || audio.size() == 0 || audio.size() % 2 != 0 ||
            !FactSpeech.matches(expected, transcript.toString())) return null;
        return audio.toByteArray();
    }
}
