package com.white.anita;

import java.io.IOException;
import org.json.JSONArray;
import org.json.JSONObject;

final class FactDataFixtureTest {
    public static void main(String[] args) throws Exception {
        FactData.Query today = FactData.parse("Hey Anita, hava nasıl?");
        equal("mersin", today.city);
        equal(false, today.tomorrow);
        FactData.Query tomorrow = FactData.parse("İstanbul'da yarın hava nasıl olacak?");
        equal("istanbul", tomorrow.city);
        equal(true, tomorrow.tomorrow);
        equal("adana", FactData.parse("Adana hava kaç derece?").city);
        equal(null, FactData.parse("Yarın dolar kaç lira?"));
        equal("ankara", FactData.parse("Ankara için hava durumu").city);
        equal("mersin", FactData.parse("Şu an hava kaç derece?").city);
        equal(null, FactData.parse("Mersin'de önümüzdeki hafta hava nasıl olacak?"));
        equal(null, FactData.parse("Dolar nedir?"));
        equal(null, FactData.parse("Dolar nedir ve neden yükselir?"));
        equal(null, FactData.parse("100 dolar kaç lira?"));
        equal(null, FactData.parse("Hava almaya çıkalım mı?"));
        equal(7, FactData.parse("Döviz kurları nasıl?").currencies);
        equal(1, FactData.parse("Dolar ne kadar?").currencies);
        equal(6, FactData.parse("Euro ve sterlin kaç TL?").currencies);

        JSONObject forecast = new JSONObject()
            .put("current", new JSONObject().put("time", "2026-12-28T08:30")
                .put("temperature_2m", 13.5).put("weather_code", 0))
            .put("daily", new JSONObject()
                .put("time", new JSONArray().put("2026-12-28").put("2026-12-29").put("2026-12-30"))
                .put("temperature_2m_min", new JSONArray().put(7).put(-0.5).put(8))
                .put("temperature_2m_max", new JSONArray().put(15).put(16).put(17))
                .put("weather_code", new JSONArray().put(0).put(80).put(2)));
        FactData.Result weather = FactData.weather(today, "Mersin", forecast);
        equal("14 °C", weather.card.getString("value"));
        equal(3, weather.card.getJSONArray("rows").length());
        equal("Open-Meteo", weather.card.getString("source"));
        equal("İstanbul için yarın en düşük -1 derece, en yüksek 16 derece, sağanak yağışlı.",
            FactData.weather(tomorrow, "İstanbul", forecast).speech);

        JSONObject exchange = new JSONObject().put("result", "success").put("base_code", "TRY")
            .put("time_last_update_unix", 1798416151L).put("time_next_update_unix", 1798503741L)
            .put("rates", new JSONObject().put("USD", 0.02312).put("EUR", 0.02).put("GBP", 0.015));
        FactData.Result rates = FactData.rates(FactData.parse("Döviz kurları nasıl?"), exchange);
        equal("Bir Amerikan doları 43 lira 25 kuruş. Bir avro 50 lira. Bir İngiliz sterlini 66 lira 67 kuruş.",
            rates.speech);
        equal("43,25 TL", rates.card.getJSONArray("rows").getJSONObject(0).getString("value"));
        equal("Günlük kur · 28 Ara 2026 03:02", rates.card.getString("footer"));
        equal(1, FactData.rates(FactData.parse("Dolar ne kadar?"), exchange)
            .card.getJSONArray("rows").length());

        exchange.getJSONObject("rates").put("USD", 0);
        try {
            FactData.rates(FactData.parse("Dolar ne kadar?"), exchange);
            throw new AssertionError("Sıfır kur kabul edildi");
        } catch (IOException expected) {
            // Kaynakta geçersiz kur varsa yanıt üretilmez.
        }
        System.out.println("FactData fixture tests passed");
    }

    private static void equal(Object expected, Object actual) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }
}
