<div align="center">

<img src="visual-lab/tul-overlay.webp" alt="ANITA — dijital asistan" width="156">

# ANITA

**Advanced Neural Intelligence & Task Assistant**

### Kişisel zekâ. Doğal iletişim. Akıllı cihaz kontrolü.

**ANITA By WHİTE AI**

`ANDROID` · `VOICE-FIRST` · `PERSONAL AI` · `PRIVACY BY CHOICE`

**Son beğenilen tablet sürümü / Last tablet design accepted: 0.4.67**

Voice-first personal AI assistant for Android, combining a floating companion, natural conversation and permission-aware device control.

[Proje durumu](#proje-durumu) · [Yetenekler](#yetenekler) · [İlk kullanım](#ilk-kullanım) · [Geliştirme](#geliştirme)

</div>

---

## Önsöz

ANITA, yapay zekâyı yalnızca soru sorulan bir sohbet ekranından çıkarıp günlük yaşamın doğal bir parçası haline getirmek için geliştirilen kişisel asistan projesidir.

WHİTE AI'ın vizyonu; kullanıcısını anlayan, gerektiğinde kendi fikrini söyleyen, doğal bir sesle iletişim kurabilen ve cihaz üzerinde gerçek görevleri yerine getirebilen tek bir dijital yardımcı oluşturmaktır. ANITA bu vizyonun Android telefon ve tabletler üzerindeki ilk ürünüdür.

Her yeni yeteneğimizin ölçütü aynıdır: gerçek kullanımda işe yaraması, kullanıcının kontrolünü koruması ve çalışan özellikleri bozmadan gelişmesi.

## Proje durumu

> **Geliştirme aşamasındaki kişisel Android asistanı.** Henüz genel kullanıma yönelik üretim sürümü değildir.

| Durum | Sürüm | Kanıt |
| :--- | :--- | :--- |
| Önceki imzalı sürüm | **0.4.60** | [İmzalı derleme](https://github.com/SiRReaLSTaR/Anita/actions/runs/52406754328) · [Kaynak](https://github.com/SiRReaLSTaR/Anita/tree/0a6d8cdd89f1ff906e7541ac1e0dc943e52c8a2f) |
| Honor Pad 10 üzerinde kullanıcı tarafından doğrulanan önceki referans | **0.4.44** | [Kaynak etiketi](https://github.com/SiRReaLSTaR/Anita/tree/v0.4.44) |
| Ana dalın uygulama kaynakları | **0.4.59** | [Takvim kaynak birleştirmesi](https://github.com/SiRReaLSTaR/Anita/commit/e00f80ad0095b4a5b2824e7f5652019fc9bba3e3) |
| Haritalar cihazda doğrulanan aday | **0.4.63** | [Kaynak](https://github.com/SiRReaLSTaR/Anita/tree/7369598f18f23f4e7aa199a3fceb880f2142378d) · [İmzalı derleme](https://github.com/SiRReaLSTaR/Anita/actions/runs/52943246268) |
| Karargâh test adayı | **0.4.66** | Bu dal; fiziksel cihaz doğrulaması bekleniyor. |
| Ayrı imzalı test adayı — 29 Aralık 2026 | **0.4.61** | [Başarılı otomatik derleme](https://github.com/SiRReaLSTaR/Anita/actions/runs/52413210851) · [Aday kaynak](https://github.com/SiRReaLSTaR/Anita/tree/a641fb964346087a30cf780680c70e51739b45c6) |

Derleme ve otomatik testlerin başarılı olması, fiziksel cihaz testinin yerine geçmez. Yeni adayların kullanıcı onayı ayrıca doğrulanır.

## Yetenekler

### Doğrulanmış temel deneyim

- **Doğal sesli sohbet:** Gemini Live ile karşılıklı Türkçe konuşma ve isteğe bağlı internet araştırması.
- **Yüzen ANITA:** Diğer uygulamaların üzerinde görüntülenebilen, taşınabilir holografik avatar; sesli uyandırma ve uyku modu.
- **Cihaz kontrolü:** Yüklü uygulamaları adlarıyla açma, medya sesi, ekran parlaklığı ve şarj durumu.
- **Ekran işlemleri:** Ekran görüntüsü alma ve Android paylaşım panelini açma.
- **Karakter:** Samimi, dobra, gerektiğinde eleştirel ve saygılı iletişim.

### Yeni geliştirmeler — cihaz doğrulaması bekleyen yetenekler

| Yetenek | Kapsam |
| :--- | :--- |
| Profesyonel prompt ve araştırma kartları | Kopyalanabilir içerik, kısa yanıtlar ve kaynak gösterimi. |
| Uygulama içi arama | Desteklenen servislerde arama başlatma. |
| Ekran zekâsı ve Kalem | Ekranı veya kullanıcının seçtiği bölgeyi analiz etme, metni çevirme. |
| Yerel hafıza | Açıkça kaydedilen kısa notları listeleme ve silme. |
| Takvim | Cihazda görünür takvimi okuma ve kullanıcının kaydedeceği etkinlik taslağını açma. |
| Hava durumu ve döviz | Kaynaklı hava tahmini ve günlük referans birim kur bilgisi (0.4.60 ile eklendi; anlık banka kuru değildir). |

### Google Haritalar aday sürümü (0.4.63)

- “Anita, neredeyim?”, “Haritada Mersin Forum AVM’yi göster”, “Mersin Forum’a yaya yol tarifi”, “Mersin Forum’a araçla yol tarifi”.
- Google Haritalar yüklüyse doğrudan ilgili aramayı, harita görünümünü veya yol tarifini açar. Başlangıç konumunu Google Haritalar kendi izinleriyle belirler.
- ANITA'nın dahili haritası, GPS izni ve konum/rota servisleri bu paketten çıkarıldı. Yüzen Live, normal uygulama açma komutlarında olduğu gibi çalışmaya devam eder. Fiziksel cihaz testi gerekir.

### Yerel hatırlatıcılar (0.4.64 adayı)

“Anita, 5 dakika sonra beni uyar”, “yarın saat 10 su içmeyi hatırlat”, “hatırlatıcılarımı söyle”, “hatırlatıcı 1 iptal et”.
İlk kullanımda “hatırlatıcı ayarları” komutuyla bildirim ve kesin alarm izinlerini etkinleştir. Kuruldu onayı sadece cihazda alarm oluşturulduktan sonra verilir. Yüzen Live kapanmış olsa da Android bildirim gönderir; güç tasarrufu ve zorla durdurma teslimatı etkileyebilir. Kayıtlar cihazda saklanır, internet veya yeni API anahtarı gerekmez.

### Karargâh içinde Live (0.4.68 adayı)

Karargâhı terk etmeden merkezi avatar veya Live düğmesi ile tek mevcut Live oturumunu başlat, duraklat ve devam ettir. Gerçek dinleme/konuşma durumu gösterilir; ayrı mikrofon veya API entegrasyonu yoktur.

### Karargâh Premium (0.4.67 adayı)

Kullanıcının görsel onayıyla kavisli cam panel ve şeffaf çizgisiz hologram; yerel takvim/hatırlatıcı özetleri, gerçek hafıza notu kapasitesi. Yerel bilgiler yalnız çevrimdışı panelde gösterilir.

### Karargâh Modu (0.4.66 adayı)

“Anita, karargâhı aç” veya ana ekrandaki Karargâh düğmesi. Ayrı cihaz içi komuta ekranında gerçek pil, parlaklık, medya sesi, depolama, hatırlatıcı, takvim, hafıza ve Gemini yapılandırması; projelerden salt okunur kaynak incelemesi. Eski ana ekran ve yüzen asistan korunur. Eksik izinler ve bilinmeyen veriler açıkça gösterilir; fiziksel cihaz doğrulaması gerekir.

### Güncelleme Modu (0.4.65 adayı)

“Anita, güncelleme modu” veya “güncelleme modu ses / tablet / hatırlatıcı / harita”. İmzalı APK içine gömülen GitHub commit'inden seçilen tam public dosyalar okunur, seçili Gemini modeline tek inceleme istekli çağrı yapılır (mevcut API kotasını kullanır). Kart dosyaları ve commit'i belirtir. Öneriler kullanıcıya sunulur, hiçbir kod çalıştırılmaz veya değiştirilmez; GitHub yazma yetkisi yoktur. Bu ilk kapsam bütün depoyu taramaz.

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

**Test ilkesi:** Her değişiklik ayrı dalda geliştirilir; derleme, otomatik kontroller ve imza doğrulaması ardından fiziksel cihazda işlevler sınanır. 0.4.60 kaynak kodunda 16 Java test grubu ve üç JavaScript sözdizimi kontrolü ayrıca doğrulandı (29 Aralık 2026). İki eski JavaScript davranış testi kırık ve henüz CI kapsamına alınmadı; [CLAUDE.md](CLAUDE.md) içinde kayıtlıdır. Bu kontroller fiziksel cihaz doğrulaması değildir.

## Yol haritası

- [ ] Yerel komutlarda daha hızlı ve güvenilir ilk tepki
- [ ] Kullanıcı kontrollü hafıza dışa aktarma / geri yükleme
- [ ] Takvim ve hatırlatıcıların gerçek cihazda doğrulanması
- [ ] Daha seçici ve güvenilir kaynaklı araştırma
- [ ] Cihaz içi ses ve ekran işleme yeteneklerinin değerlendirilmesi

---

## English overview

ANITA is a voice-first personal AI assistant for Android, developed by WHİTE AI. It combines a floating animated companion, Gemini Live conversation, local device commands and an evolving set of user-controlled skills. The project is currently in active development; a successful CI build is not considered a substitute for physical-device validation.

## Lisans / License

ANITA kaynak kodu [Apache License 2.0](LICENSE) kapsamında yayımlanır. Üçüncü taraf bileşenleri kendi lisanslarına tabidir; mevcut lisans ve atıf metinleri korunur. ANITA ve WHİTE AI marka adları için bu lisans ayrıca bir marka kullanım izni vermez.

ANITA source code is licensed under [Apache-2.0](LICENSE). Third-party components retain their respective licenses and notices, including the original notice in [visual-lab/LICENSE.txt](visual-lab/LICENSE.txt). No trademark license is granted.

<div align="center">

**WHİTE AI**  
*Intelligence designed for everyday life.*

</div>
