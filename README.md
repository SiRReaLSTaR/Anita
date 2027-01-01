<div align="center">

<img src="visual-lab/tul-overlay.webp" alt="ANITA — dijital asistan" width="156">

# ANITA

**Advanced Neural Intelligence & Task Assistant**

### Kişisel zekâ. Doğal iletişim. Akıllı cihaz kontrolü.

**ANITA By WHITE AI**

`ANDROID` · `VOICE-FIRST` · `PERSONAL AI` · `PRIVACY BY CHOICE`

**Son imzalı test adayı / Latest signed test candidate: 0.4.68 — Karargâh Live**

Voice-first personal AI assistant for Android, combining a floating companion, natural conversation and permission-aware device control.

[Proje durumu](#proje-durumu) · [Yetenekler](#yetenekler) · [İlk kullanım](#ilk-kullanım) · [Geliştirme](#geliştirme)

</div>

---

## Önsöz

ANITA, yapay zekâyı yalnızca soru sorulan bir sohbet ekranından çıkarıp günlük yaşamın doğal bir parçası haline getirmek için geliştirilen kişisel asistan projesidir.

WHITE AI'ın vizyonu; kullanıcısını anlayan, gerektiğinde kendi fikrini söyleyen, doğal bir sesle iletişim kurabilen ve cihaz üzerinde gerçek görevleri yerine getirebilen tek bir dijital yardımcı oluşturmaktır. ANITA bu vizyonun Android telefon ve tabletler üzerindeki ilk ürünüdür.

Her yeni yeteneğimizin ölçütü aynıdır: gerçek kullanımda işe yaraması, kullanıcının kontrolünü koruması ve çalışan özellikleri bozmadan gelişmesi.

## Proje durumu

> **Geliştirme aşamasındaki kişisel Android asistanı.** Henüz genel kullanıma yönelik üretim sürümü değildir.

| Durum | Sürüm | Kanıt |
| :--- | :--- | :--- |
| Son imzalı test adayı — 31 Aralık 2026 | **0.4.68** | [Kaynak](https://github.com/SiRReaLSTaR/Anita/tree/d44472541d64bb5395004f4f9c36d5ad77fd6a35) · [Başarılı derleme](https://github.com/SiRReaLSTaR/Anita/actions/runs/53023757732) · Gerçek cihazda Live testi bekleniyor |
| Karargâh Premium görünümü — kullanıcı tarafından beğenildi | **0.4.67** | [Kaynak](https://github.com/SiRReaLSTaR/Anita/tree/6a3ba0a86142a3c1d2c97797601ee841c29ab480) · [Derleme](https://github.com/SiRReaLSTaR/Anita/actions/runs/53021850870) |
| Google Haritalar — kullanıcı tarafından doğrulanan doğrudan açılış | **0.4.63** | [Kaynak](https://github.com/SiRReaLSTaR/Anita/tree/7369598f18f23f4e7aa199a3fceb880f2142378d) · [Derleme](https://github.com/SiRReaLSTaR/Anita/actions/runs/52943246268) |
| Ana dalın uygulama kaynakları | **0.4.59** | [Takvim kaynak birleştirmesi](https://github.com/SiRReaLSTaR/Anita/commit/e00f80ad0095b4a5b2824e7f5652019fc9bba3e3) |

Derleme ve otomatik testlerin başarılı olması, fiziksel cihaz testinin yerine geçmez. Yeni adayların kullanıcı onayı ayrıca doğrulanır.

## Yetenekler

### Doğrulanmış temel deneyim

- **Doğal sesli sohbet:** Gemini Live ile karşılıklı Türkçe konuşma ve isteğe bağlı internet araştırması.
- **Yüzen ANITA:** Diğer uygulamaların üzerinde görüntülenebilen, taşınabilir holografik avatar; sesli uyandırma ve uyku modu.
- **Cihaz kontrolü:** Yüklü uygulamaları adlarıyla açma, medya sesi, ekran parlaklığı ve şarj durumu.
- **Ekran işlemleri:** Ekran görüntüsü alma ve Android paylaşım panelini açma.
- **Karakter:** Samimi, dobra, gerektiğinde eleştirel ve saygılı iletişim.

- **Google Haritalar:** Konum, hedef arama, yaya ve araç rotasını doğrudan Android Haritalar uygulamasında açma (0.4.63 cihaz testi).

### Yeni geliştirmeler — ayrı aday dallarındaki yetenekler

| Yetenek | Kapsam |
| :--- | :--- |
| Profesyonel prompt ve araştırma kartları | Kopyalanabilir içerik, kısa yanıtlar ve kaynak gösterimi. |
| Uygulama içi arama | Desteklenen servislerde arama başlatma. |
| Ekran zekâsı ve Kalem | Ekranı veya kullanıcının seçtiği bölgeyi analiz etme, metni çevirme. |
| Yerel hafıza | Açıkça kaydedilen kısa notları listeleme ve silme. |
| Takvim | Cihazda görünür takvimi okuma ve kullanıcının kaydedeceği etkinlik taslağını açma. |
| Hava durumu ve döviz | Kaynaklı hava tahmini ve günlük referans birim kur bilgisi (0.4.60; anlık banka kuru değildir). |
| Hatırlatıcılar (0.4.64) | Yerel Android alarmı, bildirim ve kesin alarm izinleri; ekran kapalı teslimat testi bekleniyor. |
| Güncelleme Modu (0.4.65–0.4.68) | İmzalı adayın sabit GitHub kaynak sürümünden seçilmiş dosyaları okur, Gemini ile öneri raporu üretir; depoya yazmaz. Gerçek API testi bekleniyor. |
| Karargâh Premium (0.4.67) | Fütüristik cam kontrol merkezi, gerçek cihaz/izin bilgileri ve ANITA avatarı; görünüm kullanıcı tarafından beğenildi. |
| Karargâh Live (0.4.68) | Var olan Live oturumunu kullanarak merkezden konuşma, duraklatma ve yeniden başlatma; otomatik kontroller geçti, cihaz testi bekleniyor. |

## Gizlilik ve kullanıcı kontrolü

ANITA'nın hedefi, cihazda yapılabilen işlemleri yerel tutmak ve bulut özelliklerini açık tercihe bağlamaktır.

- Gemini bağlantısı kullanıcı tarafından etkinleştirilir; erişim anahtarı Android'in korumalı yerel depolamasında saklanır.
- Live açıkken mikrofon sesi Google'a iletilir. Cihaz komutu daha sonra yerel olarak uygulanmış olsa da ses girdisi gönderilmiş olabilir.
- Ekran analizi ve çeviri Gemini'ye bir ekran görüntüsü; Kalem ise seçilen görüntü bölgesini gönderir. Hassas içeriklerde bu işlevleri kullanmadan önce aktarımı dikkate alın.
- Yerel hafıza varsayılan olarak paylaşılmaz. İsteğe bağlı Gemini bağlam paylaşımı ayrı bir tercihtir.
- APK yedeği uygulama verilerinin yedeği değildir; uygulamanın kaldırılması yerel notları silebilir.
- Ücretli kullanım istenmiyorsa faturalandırması kapalı bir Google AI Studio projesi kullanılmalıdır. Sağlayıcı kotaları değişebilir; sınırsız veya ücretsiz hizmet garantisi verilmez.

## İlk kullanım

1. Uyumlu **imzalı APK** dosyasını yalnızca güvenilir proje derlemesinden edinin. [GitHub Actions](https://github.com/SiRReaLSTaR/Anita/actions) üzerinden sürüm, bütünlük ve imza bilgilerini kontrol edin.
2. Cihazdaki mevcut sürümü kaldırmadan güncelleme yapın; paket kimliği ve imza eşleşmeli, yeni sürümün sürüm kodu uygun olmalıdır.
3. ANITA içinden **Gemini ayarları** bölümünü açın ve kendi API anahtarınızı girin.
4. Kullanacağınız özellikler için gerekli Android izinlerini verin; Yüzen ANITA ve Live tercihlerini etkinleştirin.

Örnek komutlar:

| Komut | Beklenen işlem |
| :--- | :--- |
| “Anita” | Sesli uyandırma |
| “YouTube” / “Instagram” | Uygulamayı açma |
| “Karart” / “Parlat” | Ekran parlaklığı |
| “Sesi kıs” / “Sesi fulle” | Medya sesini ayarlama |
| “Şarj kaç?” | Pil yüzdesini söyleme |
| “Uyku modu” | Canlı dinlemeyi duraklatma |
| “Ekran görüntüsü al” | Görüntü yakalama |
| “Mersin Forum’a yaya yol tarifi” | Google Haritalar rotası (0.4.63+) |
| “5 dakika sonra beni uyar” | Yerel hatırlatıcı (0.4.64+) |
| “Güncelleme modu” | Kaynak kodu öneri raporu (0.4.65+) |
| “Karargâhı aç” | Karargâh arayüzü (0.4.66+) |

## Geliştirme

Android Java katmanı cihaz işlemlerini, izinleri ve ses akışını yönetir. Web tabanlı görsel arayüz avatarı ve kontrol merkezini sunar; Gemini Live doğal sesli etkileşimi, yerel komut motoru ise cihaz işlemlerini üstlenir.

```text
ANITA
├── visual-lab/                 Arayüz, avatar ve kartlar
│   ├── android-test/           Android uygulaması ve komut motoru
│   ├── tests/                  JavaScript testleri
│   └── build.py                Arayüz derleme adımı
├── .github/workflows/          İmzalı APK ve otomatik testler
├── CLAUDE.md                   Geliştirme ve sürüm kuralları
├── CHANGELOG.md                Erken sürüm geçmişi
└── MIGRATION.md                Proje kökeni ve aktarım notları
```

**Teknik temel:** Android 8+ (API 26), SDK 35, JDK 21, Java, HTML/CSS/JavaScript ve Gemini API. Gerçek cihazda uyumluluk ayrıca test edilir.

Derleme için [geliştirme kuralları](CLAUDE.md), [Android derleme betiği](visual-lab/android-test/build.sh) ve [iş akışları](.github/workflows/) kullanılmalıdır. Sürüm geçmişi: [CHANGELOG](CHANGELOG.md) · [etiketler](https://github.com/SiRReaLSTaR/Anita/tags). Geliştiriciler için: [katkı kuralları](CONTRIBUTING.md) · [güvenlik politikası](SECURITY.md).

**Test ilkesi:** Her değişiklik ayrı dalda geliştirilir; derleme, otomatik kontroller ve imza doğrulaması ardından fiziksel cihazda işlevler sınanır. 0.4.60 kaynak kodunda 16 Java test grubu ve üç JavaScript sözdizimi kontrolü ayrıca doğrulandı (29 Aralık 2026). İki eski JavaScript davranış testi kırık ve henüz CI kapsamına alınmadı; [CLAUDE.md](CLAUDE.md) içinde kayıtlıdır. 0.4.68 adayında ayrıca 17 Live kontrol testi, üç ekran boyutunda görsel kontrol ve imzalı Android derlemesi geçti. Bu kontroller fiziksel cihaz doğrulaması değildir.

## Yol haritası

- [ ] Yerel komutlarda daha hızlı ve güvenilir ilk tepki
- [ ] Kullanıcı kontrollü hafıza dışa aktarma / geri yükleme
- [ ] Takvim ve hatırlatıcıların gerçek cihazda doğrulanması
- [ ] Daha seçici ve güvenilir kaynaklı araştırma
- [ ] Cihaz içi ses ve ekran işleme yeteneklerinin değerlendirilmesi

---

## English overview

ANITA is a voice-first personal AI assistant for Android, developed by WHITE AI. It combines a floating animated companion, Gemini Live conversation, local device commands and an evolving set of user-controlled skills. The project is currently in active development; a successful CI build is not considered a substitute for physical-device validation.

## Lisans / License

ANITA kaynak kodu [Apache License 2.0](LICENSE) kapsamında yayımlanır. Üçüncü taraf bileşenleri kendi lisanslarına tabidir; mevcut lisans ve atıf metinleri korunur. ANITA ve WHITE AI marka adları için bu lisans ayrıca bir marka kullanım izni vermez.

ANITA source code is licensed under [Apache-2.0](LICENSE). Third-party components retain their respective licenses and notices, including the original notice in [visual-lab/LICENSE.txt](visual-lab/LICENSE.txt). No trademark license is granted.

<div align="center">

**WHITE AI**<br>
*Intelligence designed for everyday life.*

</div>
