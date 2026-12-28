package com.white.anita;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONObject;

final class FactData {
    private static final Locale TR = new Locale("tr", "TR");
    private static final String[] CODES = {"USD", "EUR", "GBP"};
    private static final String[] NAMES = {"Amerikan doları", "avro", "İngiliz sterlini"};
    private static final Pattern[] CURRENCIES = {
        Pattern.compile("(?:^| )(?:usd|dolar(?:ı)?)(?: |$)"),
        Pattern.compile("(?:^| )(?:eur|euro|avro)(?: |$)"),
        Pattern.compile("(?:^| )(?:gbp|sterlin(?:i)?)(?: |$)")
    };
    private static final Pattern WEATHER = Pattern.compile(
        "^(?:(bugün|yarın) )?(?:(.+?) )?(?:(bugün|yarın) )?hava(?: durumu)?(?: (bugün|yarın))?(?: (nasıl(?: olacak)?|ne durumda|kaç derece|ne olacak))?$");
    private static final String RATE_WORD =
        "(?:bugün|güncel|bir|1|ve|amerikan|ingiliz|abd|usd|eur|gbp|dolar(?:ı)?|euro|avro"
        + "|sterlin(?:i)?|döviz|kur(?:u|ları|larına)?|bugünkü|kaç|ne|kadar|tl|lira|nedir|oldu|durumu|nasıl|göster|söyle)";
    private static final Pattern RATE = Pattern.compile("^" + RATE_WORD + "(?: " + RATE_WORD + ")*$");
    private static final Map<String, Cached> CACHE = new LinkedHashMap<>();
    private static final long WEATHER_TTL = 15 * 60_000L;

    private static JSONObject rateData;
    private static long rateExpiry;

    static final class Query {
        final String city;
        final boolean tomorrow;
        final int currencies;

        Query(String city, boolean tomorrow, int currencies) {
            this.city = city;
            this.tomorrow = tomorrow;
            this.currencies = currencies;
        }
    }

    static final class Result {
        final String speech;
        final JSONObject card;

        Result(String speech, JSONObject card) {
            this.speech = speech;
            this.card = card;
        }
    }

    private static final class Cached {
        final Result result;
        final long expires;

        Cached(Result result, long expires) {
            this.result = result;
            this.expires = expires;
        }
    }

    static Query parse(String text) {
        if (text == null || text.length() > 150) return null;
        String cleaned = text.trim().replaceAll("^(?:[Hh]ey[ ,]+)?[Aa]nita[ ,]+", "")
            .replaceAll("[?!.]+$", "").replaceAll("(?iu)[’'](?:daki|deki|taki|teki|da|de|ta|te)\\b", "").replace(',', ' ')
            .replaceAll("\\s+", " ").trim();
        String normalized = cleaned.toLowerCase(TR).replace("ıngiliz", "ingiliz")
            .replaceFirst("^(?:şu an|şimdi) ", "");
        if (normalized.matches(".*(?:^| )(?:hafta|dün|öbür|ertesi|gelecek|geçen|önümüzdeki|günü)(?: |$).*")) return null;
        Matcher weather = WEATHER.matcher(normalized);
        if (weather.matches()) {
            String city = weather.group(2);
            boolean tomorrow = "yarın".equals(weather.group(1))
                || "yarın".equals(weather.group(3)) || "yarın".equals(weather.group(4));
            if (city == null) city = "mersin";
            else {
                if (city.endsWith(" yarın")) {
                    tomorrow = true;
                    city = city.substring(0, city.length() - 6);
                } else if (city.endsWith(" bugün")) {
                    city = city.substring(0, city.length() - 6);
                }
                city = city.replaceFirst(" için$", "");
                if (!city.matches("\\p{L}{2,}(?: \\p{L}{2,}){0,2}")
                    || city.matches(".*(?:benim|orada|şurada|bize|burada|sence|için|neden).*")) return null;
            }
            return new Query(city, tomorrow, 0);
        }
        if (!RATE.matcher(normalized).matches()) return null;
        int currencies = 0;
        for (int i = 0; i < CODES.length; i++) {
            if (CURRENCIES[i].matcher(normalized).find()) currencies |= 1 << i;
        }
        boolean generic = normalized.contains("döviz");
        if (currencies == 0) return generic || normalized.startsWith("kurlar") ? new Query(null, false, 7) : null;
        if (!normalized.matches(".*(?:kaç|ne kadar|kur|göster|söyle).*")) return null;
        return new Query(null, false, currencies);
    }

    static Result load(Query query) throws Exception {
        if (query.city == null) return loadRates(query);
        String key = query.city + ":" + query.tomorrow;
        long now = System.currentTimeMillis();
        synchronized (CACHE) {
            Cached cached = CACHE.get(key);
            if (cached != null && cached.expires > now) return cached.result;
        }

        String name = "Mersin";
        double latitude = 36.8121;
        double longitude = 34.6415;
        if (!"mersin".equals(query.city)) {
            JSONObject location = locate(query.city);
            if (location == null) {
                String bareCity = query.city.replaceFirst("(?:daki|deki|taki|teki|da|de|ta|te)$", "");
                if (!bareCity.equals(query.city) && bareCity.length() >= 2) location = locate(bareCity);
            }
            if (location == null) throw new IOException("Şehir bulunamadı");
            name = location.getString("name").trim();
            latitude = location.getDouble("latitude");
            longitude = location.getDouble("longitude");
            if (name.isEmpty() || !Double.isFinite(latitude) || !Double.isFinite(longitude)
                || Math.abs(latitude) > 90 || Math.abs(longitude) > 180) {
                throw new IOException("Şehir bilgisi geçersiz");
            }
        }
        JSONObject data = fetch("https://api.open-meteo.com/v1/forecast?latitude=" + latitude
            + "&longitude=" + longitude + "&timezone=auto&forecast_days=3"
            + "&current=temperature_2m,weather_code"
            + "&daily=temperature_2m_min,temperature_2m_max,weather_code");
        Result result = weather(query, name, data);
        long expiry = now + WEATHER_TTL;
        synchronized (CACHE) {
            if (CACHE.size() >= 32) CACHE.remove(CACHE.keySet().iterator().next());
            CACHE.put(key, new Cached(result, expiry));
        }
        return result;
    }

    private static synchronized Result loadRates(Query query) throws Exception {
        long now = System.currentTimeMillis();
        if (rateData != null && rateExpiry > now) return rates(query, rateData);
        JSONObject data = fetch("https://open.er-api.com/v6/latest/TRY");
        Result result = rates(new Query(null, false, 7), data);
        rateExpiry = Math.multiplyExact(data.getLong("time_next_update_unix"), 1000);
        rateData = data;
        return query.currencies == 7 ? result : rates(query, data);
    }

    private static JSONObject locate(String city) throws Exception {
        JSONObject locations = fetch("https://geocoding-api.open-meteo.com/v1/search?count=5"
            + "&language=tr&name=" + URLEncoder.encode(city, "UTF-8"));
        JSONArray matches = locations.optJSONArray("results");
        if (matches == null || matches.length() == 0) return null;
        for (int i = 0; i < matches.length(); i++) {
            JSONObject candidate = matches.getJSONObject(i);
            if ("TR".equals(candidate.optString("country_code"))
                && city.equals(candidate.getString("name").toLowerCase(TR))) return candidate;
        }
        // Do not announce a fuzzy match for a different city.
        for (int i = 0; i < matches.length(); i++) {
            JSONObject candidate = matches.getJSONObject(i);
            if (city.equalsIgnoreCase(candidate.getString("name"))) return candidate;
        }
        return null;
    }

    private static JSONObject fetch(String address) throws Exception {
        HttpsURLConnection connection = (HttpsURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(3500);
        connection.setReadTimeout(3500);
        connection.setInstanceFollowRedirects(false);
        try {
            if (connection.getResponseCode() != 200) throw new IOException("Veri kaynağı yanıt vermedi");
            try (InputStream input = connection.getInputStream();
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (output.size() + count > 128 * 1024) throw new IOException("Veri boyutu geçersiz");
                    output.write(buffer, 0, count);
                }
                return new JSONObject(output.toString("UTF-8"));
            }
        } finally {
            connection.disconnect();
        }
    }

    static Result weather(Query query, String city, JSONObject data) throws Exception {
        JSONObject current = data.getJSONObject("current");
        JSONObject daily = data.getJSONObject("daily");
        JSONArray dates = daily.getJSONArray("time");
        JSONArray lows = daily.getJSONArray("temperature_2m_min");
        JSONArray highs = daily.getJSONArray("temperature_2m_max");
        JSONArray codes = daily.getJSONArray("weather_code");
        String[] dayNames = {"Bugün", "Yarın", "Ertesi gün"};

        int temperature = temperature(current.getDouble("temperature_2m"));
        Condition condition = condition(current.getInt("weather_code"));
        String value = temperature + " °C";
        String speech = city + " için şu an " + temperature + " derece, " + condition.text + ".";
        JSONArray rows = new JSONArray();
        for (int i = 0; i < 3; i++) {
            isoDate(dates.getString(i));
            int low = temperature(lows.getDouble(i));
            int high = temperature(highs.getDouble(i));
            if (low > high) throw new IOException("Sıcaklık aralığı geçersiz");
            Condition dailyCondition = condition(codes.getInt(i));
            String range = low + " / " + high + " °C";
            rows.put(row(dayNames[i] + " · " + dailyCondition.text, dailyCondition.icon, range));
            if (query.tomorrow && i == 1) {
                value = range;
                condition = dailyCondition;
                speech = city + " için yarın en düşük " + low + " derece, en yüksek " + high
                    + " derece, " + condition.text + ".";
            }
        }
        String sampled = current.getString("time");
        if (!sampled.matches("\\d{4}-\\d{2}-\\d{2}T[0-2]\\d:[0-5]\\d")) {
            throw new IOException("Hava durumu saati geçersiz");
        }
        return new Result(speech, card("weather", city, condition.icon, value,
            (query.tomorrow ? "Yarın · " : "") + condition.text, rows,
            "Model saati " + sampled.substring(11), "Open-Meteo"));
    }

    private static void isoDate(String date) throws Exception {
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) throw new IOException("Tarih geçersiz");
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
        format.setLenient(false);
        format.parse(date);
    }

    private static int temperature(double value) throws IOException {
        if (!Double.isFinite(value) || value < -100 || value > 70) throw new IOException("Sıcaklık geçersiz");
        return BigDecimal.valueOf(value).setScale(0, RoundingMode.HALF_UP).intValueExact();
    }

    private static final class Condition {
        final String icon;
        final String text;

        Condition(String icon, String text) {
            this.icon = icon;
            this.text = text;
        }
    }

    private static Condition condition(int code) throws IOException {
        switch (code) {
            case 0: return new Condition("☀️", "açık");
            case 1: return new Condition("🌤️", "az bulutlu");
            case 2: return new Condition("⛅", "parçalı bulutlu");
            case 3: return new Condition("☁️", "çok bulutlu");
            case 45: case 48: return new Condition("🌫️", "sisli");
            case 51: case 53: case 55: return new Condition("🌦️", "çiseli");
            case 56: case 57: return new Condition("🌧️", "dondurucu çise");
            case 61: case 63: case 65: return new Condition("🌧️", "yağmurlu");
            case 66: case 67: return new Condition("🌧️", "dondurucu yağmur");
            case 71: case 73: case 75: case 77: return new Condition("❄️", "kar yağışlı");
            case 80: case 81: case 82: return new Condition("🌧️", "sağanak yağışlı");
            case 85: case 86: return new Condition("🌨️", "kar sağanaklı");
            case 95: return new Condition("⛈️", "gök gürültülü sağanak");
            case 96: case 99: return new Condition("⛈️", "dolu ve gök gürültülü sağanak");
            default: throw new IOException("Hava durumu kodu geçersiz");
        }
    }

    static Result rates(Query query, JSONObject data) throws Exception {
        if (!"success".equals(data.getString("result")) || !"TRY".equals(data.getString("base_code"))) {
            throw new IOException("Kur verisi geçersiz");
        }
        long updated = data.getLong("time_last_update_unix");
        if (updated <= 0 || data.getLong("time_next_update_unix") <= updated) {
            throw new IOException("Kur güncelleme saati geçersiz");
        }
        SimpleDateFormat format = new SimpleDateFormat("d MMM yyyy HH:mm", TR);
        format.setTimeZone(TimeZone.getTimeZone("Europe/Istanbul"));
        String footer = "Günlük kur · " + format.format(new Date(Math.multiplyExact(updated, 1000)));
        JSONObject rates = data.getJSONObject("rates");
        JSONArray rows = new JSONArray();
        StringBuilder speech = new StringBuilder();
        for (int i = 0; i < CODES.length; i++) {
            if ((query.currencies & (1 << i)) == 0) continue;
            BigDecimal perLira = new BigDecimal(rates.get(CODES[i]).toString());
            if (perLira.signum() <= 0) throw new IOException("Kur değeri geçersiz");
            BigDecimal lira = BigDecimal.ONE.divide(perLira, 2, RoundingMode.HALF_UP);
            String display = String.format(TR, "%,.2f TL", lira);
            rows.put(row(CODES[i], new String[] {"$", "€", "£"}[i], display));
            if (speech.length() > 0) speech.append(' ');
            long cents = lira.movePointRight(2).longValueExact();
            speech.append("Bir ").append(NAMES[i]).append(' ').append(cents / 100).append(" lira");
            if (cents % 100 != 0) speech.append(' ').append(cents % 100).append(" kuruş");
            speech.append('.');
        }
        return new Result(speech.toString(), card("rates", "Döviz", "₺", "",
            "Türk lirası karşılığı", rows, footer, "Rates By Exchange Rate API"));
    }

    private static JSONObject row(String label, String icon, String value) throws Exception {
        return new JSONObject().put("label", label).put("icon", icon).put("value", value);
    }

    private static JSONObject card(String kind, String title, String icon, String value,
                                   String description, JSONArray rows, String footer,
                                   String source) throws Exception {
        return new JSONObject().put("kind", kind).put("title", title).put("icon", icon)
            .put("value", value).put("description", description).put("rows", rows)
            .put("footer", footer).put("source", source);
    }
}
