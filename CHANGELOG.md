# ANITA — Sürüm geçmişi / Changelog

Bu belge geliştirme ve test paketlerini kaydeder; imzalı derleme ile fiziksel cihazda kabul ayrı aşamalardır.

## 0.4.68 — Karargâh içinde Live test adayı (31 Aralık 2026)

- Karargâh hologramına veya merkezdeki Live düğmesine dokunarak aynı Yüzen ANITA Gemini Live oturumunu başlat, duraklat, devam ettir veya bağlantıyı iptal et. Mevcut ses ve yerel komut akışı korunur; ikinci mikrofon oluşturulmaz.
- Gerçek oturum durumuna bağlı dinleme/konuşma göstergesi; kişi isterse yeni oturum için mikrofon, yüzen mod izni ve Google araştırması seçer. Karargâh açıldığı için mikrofon kendiliğinden başlatılmaz.
- 0.4.67 premium görseli ve yerel bilgi kartları korunur; gerçek tablet Live testi gerekir.

## 0.4.67 — Karargâh Premium test adayı (31 Aralık 2026)

- Onaylanan uzay atmosferli, kavisli gerçekçi cam konsol; orijinal şeffaf ANITA avatarı, yapay yörünge çizgileri ve ızgara kaldırıldı.
- Gerçek bekleyen hatırlatıcı ve izinli bugün takvim özetleri (en çok üç kayıt), gerçek not kapasitesi. Bu bilgiler cihaz içi kapalı WebView dışına aktarılmaz. Görsel cam zemin yalnız boş panelleri içerir, arayüz verileri ve düğmeler gerçek HTML.
- Mevcut 0.4.66 davranışı korunur; fiziksel tablet kabulü ayrı.

## 0.4.66 — Karargâh Modu test adayı (31 Aralık 2026)

- Ayrı, cihaz içi komuta ekranı: holografik ANITA, gerçek pil/parlaklık/ses/depolama, yerel hatırlatıcılar, izinli takvim, hafıza, araştırma ve kaynak sürümü.
- “Anita, karargâhı aç” veya ana ekrandaki Karargâh düğmesi. Tablet/telefon uyumlu; ana ekran ve yüzen avatar korunur.
- Yerel veriler çevrimiçi web sayfasına aktarılmaz. Kod incelemesi yalnız açık onayla seçili Gemini kotasını kullanır; 0.4.65 istek şeması düzeltilmiştir.
- Donanım ve canlı Gemini doğrulaması ayrı yapılacaktır.

## 0.4.65 — Güncelleme Modu test adayı (31 Aralık 2026)

- “Anita, güncelleme modu”: imzalı APK'nın ait olduğu GitHub commit'inden seçili tam public kaynak dosyalarını salt okunur indirir. Ses, tablet, hatırlatıcı ve harita kapsamları seçilebilir.
- Seçili Gemini modeline tek kod inceleme isteği; rapor okunabilir/kopyalanabilir kartta, dosya listesi ve kaynak commit ile sunulur. AI önerileri test edilmemiştir.
- GitHub anahtarı, özel depo erişimi, yazma veya otomatik güncelleme yok. Kod verisi dışında not, sohbet veya hesap bilgisi gönderilmez. Fiziksel Gemini ve tablet testi gerekir.

## 0.4.64 — Yerel hatırlatıcı test adayı (31 Aralık 2026)

- ANITA'nın cihaz içindeki gerçek, tek seferlik hatırlatıcıları. Bildirim ve kesin alarm izni gerektirir; izin yoksa kurulduğunu iddia etmez.
- Dakika/saat sonra veya bugün/yarın saat komutları; bekleyen hatırlatıcıları oku, numara ile iptal et. Cihaz yeniden başladığında ve APK güncellendiğinde bekleyen kayıtlar yeniden zamanlanır.
- Live kapalıyken Android bildirim kanalı çalışır (Android pil kısıtları veya zorla durdurma teslimatı geciktirebilir). Başlıklar yalnız cihazda tutulur; Live sözlü girdisi önceden olduğu gibi Google'a iletilebilir. Fiziksel tablet testi bekleniyor.

## 0.4.63 — Doğrudan Google Haritalar test adayı (31 Aralık 2026)

- Tablet denemesi ardından dahili navigasyon ekranı yerine doğrudan Google Haritalar uygulaması açılır.
- Harita, konum, hedef arama ve yaya/araç yolu komutları tek cihaz yönlendirmesinden geçer. ANITA GPS izni istemez veya koordinat almaz.
- Yüzen avatarın ve Live oturumunun dahili navigasyon nedeniyle duraklatılması kaldırıldı. Fiziksel tablet testi bekleniyor.

## 0.4.62 — Navigasyon test adayı (31 Aralık 2026)

- Cihazda doğrulanan 0.4.60 kaynak tabanı korunarak geliştirilmiştir; 0.4.61 ayrı adayının deneysel kişilik değişiklikleri dahil edilmedi.
- İstek üzerine GPS/cihaz konumu, Dünya → ülke → şehir → hedef uçuşu, yer arama, harita sürükleme ve yakınlaştırma.
- Yaya/araç rotası, mesafe/süre ve Türkçe dönüş talimatları (OSRM); Google Haritalar’a dokunarak navigasyon. Android adres sağlayıcısı, OSM karo ve rota servisinin erişilebilirliğine bağlıdır.
- Konum izni yalnız ön planda; rota koordinatları FOSSGIS'e açık rızayla gönderilir. Konum Gemini’ye veya kalıcı ANITA hafızasına aktarılmaz. Özel APK ancak fiziksel tablet testinden sonra kabul edilir. Mevcut iki eski JS davranış testi hala başarısız; yeni navigasyon testleri ayrı çalışır.

## 0.4.61 — Aday / Candidate (29 Aralık 2026)

- Hava durumu ve günlük birim kur yanıtlarında kart ile Live sesini eşleştirmeye yönelik iyileştirmeler.
- Kibar moda dönüş için oturum içi güncelleme denemesi; fiziksel Live doğrulaması gerekiyor.
- [Aday kaynak](https://github.com/SiRReaLSTaR/Anita/tree/a641fb964346087a30cf780680c70e51739b45c6) · [Başarılı imzalı derleme](https://github.com/SiRReaLSTaR/Anita/actions/runs/52413210851).

## 0.4.60 — Kullanımdaki sürüm / Installed version (29 Aralık 2026)

- Floating Live için Open-Meteo hava durumu ve ExchangeRate-API günlük referans birim kur kartları.
- Kart, sesli sonuç ve kaynak bilgisi; tüm doğal dil miktar dönüşümleri bu özel yönlendirme kapsamında değildir.
- [Tam kaynak](https://github.com/SiRReaLSTaR/Anita/tree/0a6d8cdd89f1ff906e7541ac1e0dc943e52c8a2f) · [İmzalı derleme](https://github.com/SiRReaLSTaR/Anita/actions/runs/52406754328).
- 16 Java fixture grubu ve üç JS sözdizimi kontrolü geçti (29 Aralık kaynak denetimi). İki mevcut JS davranış testi başarısız; cihazın tüm özellikleri için kabul sonucu ayrı kaydedilmelidir.

## 0.4.59 — Takvim

- Android'de görünür takvimleri okuma, önceden doldurulmuş etkinlik formu açma; kullanıcı onayıyla kaydetme. Gmail entegrasyonu veya otomatik etkinlik oluşturma değildir.

## 0.4.58 — Kişilik seçenekleri

- İsteğe bağlı farklı konuşma tonu. Varsayılan saygılı asistana geri dönüşün aktif Live oturumunda nasıl çalıştığı ayrıca sınanmalıdır.

## 0.4.57 — Kalem

- Seçilen ekran bölgesini kırpıp Gemini'ye göndererek analiz, çeviri ve kod açıklaması; kopyalanabilir kart.

## 0.4.55–0.4.56 — Yerel hafıza

- Açıkça kaydedilen kısa notları cihazda saklama, listeleme ve silme.
- Gemini ile not paylaşımı isteğe bağlı. Uygulama kaldırılırsa yerel notlar silinebilir.

## 0.4.53–0.4.54 — Ekran zekâsı

- “Ekrana bak” ile ekran açıklaması ve ekrandaki yazıları Türkçeye çevirme.
- Ekran görüntüsü Gemini'ye gönderilir; bu işlemler tamamen çevrimdışı değildir.

## 0.4.51–0.4.52 — Uygulama içi arama

- YouTube, Instagram, TikTok ve Spotify'da doğal dil komutlarıyla arama başlatma; desteklenen uygulama bağlantılarını iyileştirme.

## 0.4.45–0.4.50 — Araştırma kartları

- Kaynaklı arama sonuçlarını yüzen, holografik kartta gösterme; prompt kartlarını ortak tasarımla birleştirme ve araştırma kartını isteğe bağlı yapma.

## 0.4.43–0.4.44 — Live kararlılığı ve gizlilik

- Gemini açık/kapalı tercihini saklama, 60 saniye sessizlikte duraklatma; Live yanıt sınırını yükseltme.
- 0.4.44, Honor Pad 10 üzerinde Mustafa tarafından sorunsuz çalıştığı bildirilen önceki referanstır.

## 0.4.26–0.4.42 — Ses, avatar ve cihaz motoru

- Yüzen animasyonlu ANITA, Live sesli sohbet, ağız hareketi ve doğal uyandırma/duraklatma.
- Türkçe yerel uygulama komutları, parlaklık/ses/pil, ekran görüntüsü ve paylaşım; isteğe bağlı internet araştırması, kopyalanabilir prompt.
- 0.4.42'de sade uygulama adları ve tek mikrofon üzerinden ölçüm amaçlı yerel komut deneyi.

[Arşivlenmiş sürüm etiketleri](https://github.com/SiRReaLSTaR/Anita/tags) · [GitHub Actions derlemeleri](https://github.com/SiRReaLSTaR/Anita/actions)

---

## Erken geliştirme arşivi

## 0.4.6 (development)
- Add explicit Turkish push-to-talk and Android Turkish speech output to Gemini Android chat without changing the text or offline prototype behavior.
- Prefer Android on-device recognition. Offer the system activity separately when needed; only transcript text is submitted to Gemini.
- Use only installed offline Turkish TTS voices, and return a readable error if no such voice is available. Stop local listening and output when the app leaves foreground.
- Keep the same app identity and test signer; increase version code to 10. No Gemini Live, continuous microphone, or new paid service.

## 0.4.5 (development)
- Allow manual selection between Gemini 3.1 Flash-Lite and Gemini 3.5 Flash-Lite using the same user-provided key.
- Display the selected model and an in-progress indicator. Increase the provider idle read timeout to 55 seconds.
- Preserve opt-in text-only behavior, and start a fresh model context on an explicit model change. Never retry or switch models automatically.
- Keep the signed update path and unchanged Tül animation. The device’s availability of each Gemini model must be tested live.

## 0.4.4 (development)
- Keep the original Gemini model turn, including continuation metadata, in recent chat history without displaying hidden thoughts.
- Show HTTP status on provider errors and allow a manual retry without adding a duplicate user bubble or changing models.
- Test artifact uses the existing signing key and version code 8. The owner’s 0.4.3 screenshot showed one live response followed by a generic provider error; 0.4.4 needs a live follow-up test.


## 0.4.3 (development)
- Add opt-in Gemini 3.1 Flash-Lite text chat in Android with bounded recent turns, no automatic retry, provider or model fallback.
- Store the user's credential with Android Keystore-backed encryption and keep it out of the WebView. Keep the WebView itself offline.
- Preserve the Tül animation code and existing offline note/task simulation. No live voice, tools or persistent conversation.
- Use the product signature ANITA By WHİTE AI. Keep the existing dedicated test signer; bump Android version code to 7.
- Build and fixture tests do not replace a live Gemini call or physical tablet installation.

## 0.4.2 (development)
- Use ANITA for the product and WHİTE AI for the studio throughout the prototype UI.
- Require the existing, dedicated test signing key for Android builds; never create a replacement key implicitly.
- Keep application ID `com.white.anita`; move to version code 6. Prior temporary-key builds require a one-time reinstall.
- Leave Tül rendering, animations and sentiment behavior unchanged. This is not a production release.

## 0.4.1 (development)
- Deliberate wink closes one eye; idle blinks still close both.
- On Honor Pad 10, Mustafa confirmed smiling, sadness and manual wink.

## 0.4 Foundation (development, 2026-12-21)
- Restored original concept PNG with matching source SHA.
- Renamed runtime UI and Android package to ANITA / com.white.anita.
- Preserved character rendering and simulation behavior.
- Brand: WHİTE AI. Product: ANITA.
- APK build and device tests pending. AI not connected. Not approved for release.
