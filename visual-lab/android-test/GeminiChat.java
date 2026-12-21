package com.white.anita;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.HttpsURLConnection;
import org.json.*;

final class GeminiChat {
    static final String MODEL = "gemini-3.1-flash-lite";
    private static final String ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL + ":generateContent";
    static final int HISTORY = 8;

    static JSONObject turn(String role, String text) throws JSONException {
        return new JSONObject().put("role", role).put("parts", new JSONArray().put(new JSONObject().put("text", text)));
    }

    static JSONObject body(JSONArray history, String prompt) throws JSONException {
        JSONArray contents = new JSONArray();
        for (int i = Math.max(0, history.length() - HISTORY); i < history.length(); i++) contents.put(history.getJSONObject(i));
        contents.put(turn("user", prompt));
        JSONObject instruction = new JSONObject().put("parts", new JSONArray().put(new JSONObject().put("text",
            "Sen WHİTE AI'ın ANITA adlı asistanısın. Türkçe, doğal ve kısa yanıt ver. " +
            "Gerçekleştiremediğin aramalar, cihaz işlemleri, kayıt veya bildirimler yaptığını söyleme. " +
            "Kullanıcı istemedikçe kendinden bahsetme.")));
        return new JSONObject().put("systemInstruction", instruction).put("contents", contents)
            .put("generationConfig", new JSONObject().put("maxOutputTokens", 700)
            .put("thinkingConfig", new JSONObject().put("thinkingLevel", "minimal")));
    }

    static String answer(JSONObject data) throws JSONException, IOException {
        JSONObject feedback = data.optJSONObject("promptFeedback");
        if (feedback != null && feedback.has("blockReason")) throw new ChatException("Gemini bu isteğe yanıt veremedi.");
        JSONArray candidates = data.optJSONArray("candidates");
        JSONObject candidate = candidates == null ? null : candidates.optJSONObject(0);
        JSONObject content = candidate == null ? null : candidate.optJSONObject("content");
        JSONArray parts = content == null ? null : content.optJSONArray("parts");
        StringBuilder text = new StringBuilder();
        if (parts != null) for (int i = 0; i < parts.length(); i++) {
            JSONObject part = parts.optJSONObject(i);
            if (part != null && !part.optBoolean("thought") && part.opt("text") instanceof String) text.append(part.getString("text"));
        }
        String result = text.toString().trim();
        if (result.isEmpty()) throw new ChatException("Gemini metin döndürmedi. Daha kısa bir mesajla tekrar dene.");
        if ("MAX_TOKENS".equals(candidate.optString("finishReason"))) result += "\n\n[Yanıt uzunluk sınırına ulaştı.]";
        return result;
    }

    static String statusMessage(int status) {
        switch (status) {
            case 400: return "Gemini isteği kabul etmedi. Anahtarını ve projenin Gemini erişimini kontrol et.";
            case 401: case 403: return "Gemini erişimi reddedildi. Anahtarı ve proje izinlerini kontrol et.";
            case 404: return "Bu Gemini modeli projende kullanılamıyor.";
            case 429: return "Gemini kota sınırına ulaşıldı. Başka modele geçilmedi.";
            default: return "Gemini şu anda yanıt veremiyor. Sonra tekrar dene.";
        }
    }

    static String send(String apiKey, JSONArray history, String prompt) throws IOException, JSONException {
        HttpsURLConnection c = (HttpsURLConnection) new URL(ENDPOINT).openConnection();
        try {
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(10000);
            c.setReadTimeout(20000);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            c.setRequestProperty("Accept", "application/json");
            c.setRequestProperty("x-goog-api-key", apiKey);
            byte[] payload = body(history, prompt).toString().getBytes(StandardCharsets.UTF_8);
            c.setFixedLengthStreamingMode(payload.length);
            try (OutputStream out = c.getOutputStream()) { out.write(payload); }
            int status = c.getResponseCode();
            if (status != 200) throw new ChatException(statusMessage(status));
            try (InputStream in = c.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int count;
                while ((count = in.read(buffer)) != -1) {
                    if (out.size() + count > 262144) throw new ChatException("Gemini yanıtı çok büyük.");
                    out.write(buffer, 0, count);
                }
                return answer(new JSONObject(new String(out.toByteArray(), StandardCharsets.UTF_8)));
            }
        } catch (SocketTimeoutException e) {
            throw new ChatException("Gemini zamanında yanıt vermedi. İstersen yeniden gönder.");
        } finally {
            c.disconnect();
        }
    }

    static final class ChatException extends IOException {
        ChatException(String message) { super(message); }
    }
}
