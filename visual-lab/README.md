# WHİTE Lab 0.4 • Tül • 21 Aralık 2026

Sınırlı sağ-sol dönüş, gülümseme ve üzülme için kaş, yanak, çene, baş ve dudak hareketleri eklendi. Geçişler yaklaşık 4,6 saniyede nötre yaklaşır. Yazılı Türkçe örnekler yerel kurallarla değerlendirilir. Ses tanıma veya genel duygu anlama bağlı değildir. G0 ve diğer portreler değişmedi.

Son APK’dan çıkarılan ekranla Chromium ve SwiftShader altında altı metin denemesi geçti. 1024×600 taşması giderildi. 360×800, 390×844, 800×1280 ve 1024×600 boyutlarında kapsayıcı taşmadı. Panel, simge, büyütme denendi. 1536×887 önizlemesi ve 335 karelik sessiz hareket kaydı oluşturuldu. Fiziksel cihaz testi yapılmadı.

Android 8+, paket tr.white.hologram.mimic. Geçici v2/v3 imzası ve ZIP doğrulandı. SHA-256 676bc53161df7115e44cac0e73f68f2176e20fa3ef646828f49434d5ea0cb844.

## Arşiv

# WHİTE Lab 0.3 • Tül • 21 Aralık 2026

Tül için dar açılı, dokulu üç boyutlu yüzey denemesi. 144 × 144 hücreli ön kabukta kafatası, burun, çene eklemi, göz çukurları ve boyun için ayrı derinlik profilleri var. Göz kapağı ve dudak ışıklarını shader hesaplıyor. Göz kırp, Bakış ve Konuşma denemeleri eklendi. Parmağı izleme sınırlı açıda. Toz ve Prizma değişmedi. G0 ile veri bağlantısı yok.

Konuşma düğmesi benzetim yapıyor. Ses dene ile seçilen kaydın genliği çene açıklığını sürüyor. Türkçe fonem senkronu ve model yanıtı yok. WebGL kaybında sabit görsele dönülür. Mikrofon, Android kurulumu, pil ve akıcılık fiziksel cihazda doğrulanmadı.

İlk arayüz testinde kapanmayan bölüm etiketi yüzün alanını daralttı. Düzeltme sonrası APK’dan alınan arayüz Chromium ve SwiftShader ile 1536 × 887, 390 × 844, 800 × 1280 ve 1024 × 600 boyutlarında denendi. Önizleme kontrollü zaman adımlarıyla çizilen 150 karelik sessiz simülasyondur.

Android SDK 35, JDK 21, Python 3 ile android-test/build.sh. Ayrı paket tr.white.hologram.tul, Android 8+. Geçici test imzası v2 ve v3 doğrulandı. 2.822.755 bayt. SHA-256 5e60cf6669eecea36dd5532efc293ea4442e56204bcaa7f2bf282cae4611dd30.

## Arşiv

# WHİTE Lab 0.2.0 · 21 Aralık 2026

Honor Pad 10 ekranlarında dört figürün de kaybolması üzerine çizim değiştirildi. Portre katmanı doğrudan concept.png içindeki dört özgün çizimi gösterir. Yüz sabittir. Canvas katmanı yalnızca ışık, dokunma dalgası, parçacık ve ses düzeyi animasyonlarını çizer. Eski WebGL deneyinin kaynakları geçmişe dönük inceleme için tutuldu ve APK içeriğine dahil edilmedi. Yüz döndürme, çene ve dudak hareketi bu sürümde yoktur.

Ayrı uygulama kimliği tr.white.hologram.light. G0 veya Lab 0.1 kaldırılmadan kurulabilir. Kalıcı kayıt ve yapay zekâ yoktur. Python 3, JDK 21 ve Android SDK 35 ile android-test/build.sh çalıştırılır. Test anahtarı her derlemede değişir.

APK SHA-256 7aaf209ea78ad37da6867b34a2ca680e39a63d1fd7378364ea53180a64e0ca27. V2 ve V3 imza, hizalama, ZIP bütünlüğü doğrulandı. Paketten alınan arayüz Chromium’da WebGL kapalıyken 1536×887, 390×844, 800×1280 ve 1024×600 boyutlarında kontrol edildi. 1024×600 görünümünde ilk testte kaybolan seçimler düzeltildi. Dört görünüm, büyütme, panel, küçültme ve akış başlangıcı son denemede geçti. Android kurulumu ve mikrofon fiziksel cihazda sınanmadı.

## Önceki 0.1 denemesinin arşivi

# WHİTE GENESIS • Holografik yüz denemesi

21 Aralık 2026 · Görsel karar dosyası V0.1 · Android G0 temel kodu a23efbcd · feature/white-hologram-lab

**Karar önerisi** — Tül’ün dış hatlarını koru. Dinlerken yüzdeki yıldızları azalt, konuşma sırasında Yankı’nın ince konturlarını yalnızca çene ve yanaklarda görünür kıl. Saç ve omuzlar sessiz anlarda da karakteri tanıtır. Birden fazla asistan ya da kimlik yok. Nihai yüz ve APK değişikliği için görsel onay bekleniyor.

## 1. Referansın okuması

Gönderilen dikey kayıt yaklaşık 16,79 saniye, 512 × 910 piksel, nominal 30 kare/sn. FFmpeg ile 500 video karesi çözüldü. Ses izi 16,67 saniye. Zaman çizelgesi düzenli örneklere ve ses düzeyi ölçümlerine dayanıyor. Geçişler yaklaşık. Telefon kamerası bir monitörü çekiyor. Perspektif, ekran taraması, pozlama ve video sıkıştırması görülen parlamayı etkileyebilir. Kayıttan çizim motorunu, kaynak kodunu, gerçek render hızını veya canlı yapay zekâ bağlantısını belirleyemeyiz.

| Zaman | Gözlem | WHİTE için sonuç |
|---|---|---|
| 0–1 sn | İki karakter yan yana, üstte tanıtım başlığı. Sol formda mavi kenar ve sıcak merkez, sağda uzun lifler ve soğuk gövde. | Küçük ekranda saç ayrımı ve göz ışığı ana tanıma işaretleri. |
| 1–2,8 sn | APEX sol omuz ve boyun kıvrımından yukarı doğru dağılan noktalardan toplanıyor. Dış mavi halka ve çeneye doğru daralan yatay kesitler sabitleniyor. | Açılış bir kez oynasın. Kullanıcı konuşmayı bitmesini beklemeden başlatabilsin. |
| 2,8–4,8 sn | MIRA’nın lifleri önce dönen kompakt bir form. Baş ve omuz silueti incelerek açılıyor. Göğüste beyaz çekirdek, yatay yayılma, ardından saç ve köprücük çizgileri beliriyor. | Saç, yüz ve gövdeye ayrı zaman eğrileri. Parlaklığı sınırlı, ani tam ekran flaş yok. |
| 4,8–7,2 sn | APEX’in yatay çizgileri merkezde bükülüyor. Altın boyun dalları omuzlara düşüyor, arka planda iki yana dalga yayılıyor. Konuşma yazılarıyla turuncu alan genişliyor. | Güç hissi geometriden ve sıcak-soğuk karşıtlığından geliyor. Erkek karakter bu çalışmaya eklenmedi. |
| 7,2–10,4 sn | MIRA’da yüzün içi koyu, çene keskin. Şakaktan omuzlara kesintisiz gümüş lifler var. Yüz ortası camgöbeğine doğru parlıyor. Arka çizgiler yüzün önüne geçmiyor. | Konuşma için yalnızca ağzı büyütmek yetmez. Bakış, baş yönü ve ışık aynı ritmi paylaşmalı. Net dudak-fonem eşleşmesi videodan kanıtlanamıyor. |
| 10,4–12 sn | Parmak APEX’in yüzüne yaklaşıyor. Eş merkezli halkalar ve parçacık bozulması var. | Dokunmaya kısa bir yerel tepki uygun. Videoda gerçek dokunmatik algılama kanıtı yok. |
| 12–14 sn | İki görüntü yeniden yan yana. Kaynak dosyalar ve çizimler tanıtılıyor. | Özgün çizim ve açık lisanslı temel geometri kullanıldı. Referansın pikseli, sesi ve kaynak paketi dağıtıma alınmadı. |
| 14–16,79 sn | Satın alma, yorum ve kendi sesini kullanma çağrısı. | Bu bölüm ürün tanıtımı. Mobil performans veya çevrimdışı kullanım kanıtı sunmuyor. |

**Ölçüm.** Kareleri yarı çözünürlüğe indirip 30 × 30 piksellik sabit pencerelerde 15’er karenin RGB ortalamasını aldım. APEX için merkez (136,155) ve MIRA için (130,142). APEX 5,0–5,5 sn’de (209,123,26), 6,5–7,0 sn’de (231,169,58). MIRA 7,5–8,0 sn’de (40,57,163), 9,5–10 sn’de (50,81,191). İkinci çiftte mono ses RMS düzeyi yaklaşık −12,7’den −8,4 dBFS’ye çıkıyor. Bu örnekler parlaklık değişimini destekliyor. Karışık tanıtım sesi ve kamera hareketi nedeniyle sesin animasyonu doğrudan sürdüğünü kanıtlamıyor.

## 2. Dört görünüm ve ekranlar

| Konsept panosu | Dil | Risk ve karar |
|---|---|---|
| Sol üst • Tül | Ortadan ayrılan gümüş lifler, ince bakış, koyu ve az çizgili yüz | En iyi siluet. İfade soğuk kalırsa alt göz kapağı ve çene ışığı yumuşatılmalı. |
| Sağ üst • Toz | Parçacıklardan oluşan insan yüzü, asimetrik saç dağılımı | Daha okunur mimik. Küçük ekranda nokta gürültüsü ve yüksek çizim yükü. |
| Sol alt • Prizma | Kısa saç, mor kırılma katmanları ve eğik yörünge | Baş hareketinde derinlik güçlü. Cam etkisi için mobilde gerçek kırılma yerine önceden hesaplı renk rampası. |
| Sağ alt • Yankı | Yatay kesitler, tek ark ve dikey teller | Ses tepkisi okunaklı. Küçük boyutta harelenmeyi azaltmak için çizgi sayısı düşürülmeli. |

Panodaki görseller sanat hedefidir. Canlı prototip dört farklı geometrik yorum sunar. Gerçek insan ayrıntısı, saç simülasyonu ve kırılma düzeyi hedef çizimlerin gerisinde. Yüzeyi 468 köşe, 898 üçgen içeren genel MediaPipe modelinden örnekledim. Oranlar, renkler, lifler ve hareketler bu denemeye özgü. Model bir kişinin taraması değil. Tarayıcıda kamera veya yüz takibi yok.

- Telefon dikeyde yüz üstte, sohbet ve sabit giriş altta. Yatay tablette görsel solda, mesajlar sağda. Dikey tablette satır uzunluğu sınırlı. Konuş ve Yaz ayrı. Ataş yalnızca dosya adını gösteriyor.
- Ayarlar → Ekran örnekleri içinde beş görünüm denenebilir. Sağ üstteki iç içe dikdörtgen yüzen paneli açar. Eksi simgeye indirir. Sürükleyip dokunarak geri dönülür. Bu, sayfa içi bir denemedir. Android uygulamalarının üzerine çıkmaz.
- Akışı izle yaklaşık 21 saniyelik durum döngüsüdür. Yüzü sürükle. “Not al mavi dosya” ve “Görev ekle faturayı kontrol et” yalnızca sekmede kayıt tutar. Ayarlar’dan kontrol et. Yenileme bu kayıtları siler. Geçici denemede alarm, belge analizi, canlı araştırma ve model yanıtı yoktur.
- Konuş, kullanıcının onayıyla ses düzeyini ölçer. Ses dene, kısa bir yerel kayıt oynatır. Dosya seçimi için 12 MiB sınırı yalnızca bu ses denemesinde geçerli. Tarayıcı mikrofon için güvenli bağlantı ve izin isteyebilir. Kaydı dışarı gönderen kod yok. Gizlenince ses kapatılır.
- Tasarım adları yalnızca prototip karşılaştırması içindir. Üretimde tasarım seçicileri ve Akışı izle kaldırılacak. Görevler ve hafıza, kayıt görünümleri olarak bulunacak.

## 3. Hareket sözleşmesi

| Durum | Görsel hedef | Üretim tetikleyicisi |
|---|---|---|
| Bekleme | Seyrek göz kırpma, düşük hızlı dalga | Aktif istek ve oynatma yok |
| Dinleme | Hafif eğilme, giriş sesine göre ışık, ağız kapalı | Mikrofon gerçekten açıldı ve PCM geliyor |
| Düşünme | Aşağı kayan bakış, mor şakak ışığı | İstek kabul edildi, araç veya yanıt bekleniyor |
| Konuşma | Çene, dudak ve yanak parlaması | Hoparlörün oynatma zaman çizelgesi |
| Araştırma | Yanal bakış ve ince tarama | Arama aracının başlangıcı ve bitişi |
| Görev yürütme | Omuzdan çekirdeğe akış | İş adımı çalışıyor |
| Tamamlanma | Tek tur mint ışık ve baş hareketi | İşlem sonucu doğrulandı, kayıt veya teslim alındı |
| Bağlantı kaybı | Kısa renk sönümü ve tek satır uyarı | Aktif kanal kapanması veya zaman aşımı |
| Çevrimdışı | Gümüş düşük güç görünümü, yerel giriş açık | Uzak servis kullanılamıyor, yerel motor hazır |

Prototipte davranışların bir bölümü ortak parlaklık veya hız değişimi kullanır. Tarayıcının online/offline olayı yalnızca bağlantı işaretidir. Hizmet sağlığı için üretimde ayrı denetim gerekir. Hata kodları tanı görünümüne gidecek. Kullanıcıya tekrar deneme veya yerelde devam seçeneği sunulacak.

**Tek yönlü bağlantı.** G0 android/web/main.jsx dosyasındaki window.whiteEvent, liveStarting, liveReady, liveSpeaking ve mevcut mode durumları korunacak. Yeni adaptör yalnızca sıra numarası, oturum, zaman damgası, durum, giriş/çıkış genliği ve doğrulanmış sonuç bilgisi taşıyacak. liveStarting bağlantı aşamasıdır. Mikrofon açıldı sayılmayacak. Görüntüleyici Android.send çağırmayacak. Anahtar, belge ve sohbet metni almayacak. Bozuk veya eski olay atılacak. Durum çekirdeği ile ağ durumu ayrı tutulacak. Ses kesildiğinde aynı oturuma ait geç yanıtın çeneyi yeniden oynatması engellenecek.

**Ses.** Prototip Web Audio AnalyserNode ile 1024 örneklik pencerelerin kare ortalamasının karekökünü alıp yumuşatır. Yerel dosya çene ve enerjiye, mikrofon yalnızca enerjiye bağlanır. Üretimde Gemini Live çıkışı için oynatılan PCM zaman damgası, Android TTS için mevcutsa ses tamponu ve oynatma saatine göre gecikme telafisi kullanılacak. Sadece “konuşuyor” olayı geldiğinde kesin dudak eşleşmesi iddia edilmeyecek. İkinci aşamada Türkçe için dudak kapanması (p, b, m), yuvarlama (o, ö, u, ü), açıklık (a, e) gibi ağız şekilleri zamanlanacak. Ham ses tanı kayıtlarına yazılmayacak.

**Yalıtım.** Tek merkezi motor, aynı sohbet ve aynı hafıza korunur. Yüzen panele geçişte etkin çizim yüzeyi devredilir. İkinci model, ikinci mikrofon veya ikinci iş döngüsü başlatılmaz. Önce ayrı bir görsel bileşen, hata sınırı ve kare gözcüsü. Kayıp WebGL bağlamında Canvas, ikinci hatada metin ve normal giriş. WebView süreci tamamen ölürse JS hata sınırı yetmez. Üretim için kritik görevlerin yerel serviste korunması ve ayrı çizim yüzeyi süreç çökmesiyle sınanmalı. Mevcut kayıt şeması ve anahtar kasasına görsel katman yazmayacak.

## 4. Motor ve kaynak kararı

| Teknoloji | Kullanım kararı | Maliyet |
|---|---|---|
| WebGL | Bu prototipte doğrudan nokta tamponu ve tek çizim çağrısı. WebView üzerinde ilk aday. | Sürücü ve bağlam kaybı riski, yüksek çözünürlükte piksel maliyeti |
| GLSL | Bakış, çene, ışık geçişi ve parçacıklar tek vertex programında. Fragment aşaması yumuşak nokta. | Fazla saydam katman GPU yükünü artırır |
| Three.js | GLB ve yüz deformasyonları gerektiğinde seçili modüllerle dene. Güncel WebGLRenderer WebGL 2 istiyor. | Daha fazla JS, yükleme ve bellek. Basit nokta yüzeyinde zorunlu değil |
| Blender | Onaydan sonra özgün topoloji, saç eğrileri ve yüz şekilleri için çevrimdışı üretim | Telefona kurulmaz. Dışa aktarma kontrolü gerekir |
| glTF / GLB | Tek paket, ortak rig ve morph hedefleri. Küçük doku ve düşük ayrıntı kopyaları. | Sıkıştırılmış dosya boyutu GPU belleğini göstermez |
| GPU parçacıkları | Rastgele tohumlar bir kez yüklenir. Zaman ve ses kare başına güncellenir. | Saydam örtüşmeyi sınırlamak gerekir |
| Android OpenGL ES / Filament | WebView hedefi tutmazsa ayrı SurfaceView ile ölç. Filament GLB ve malzeme için aday. | ABI başına yerel kütüphane, yüzey yaşam döngüsü, entegrasyon ve APK artışı |
| Canvas 2D | WebGL yoksa sadeleştirilmiş 3B izdüşüm. Mini simgede CSS veya Android vektör. | Çok sayıda noktada ana iş parçacığı pahalı. Arka planda çizimi kes |

Ücretli paket, model çağrısı veya API kullanılmadı. MediaPipe tabanı Apache 2.0 lisansıyla birlikte dağıtılır. Tasarım onayından sonra özgün üretim modeli için kaynak ve lisans envanteri tekrar gözden geçirilmeli.

## 5. Android doğrulama ve kabul kapıları

Aşağıdaki değerler **hedef**, ölçüm sonucu değildir. Honor Pad 10 ve en az bir orta sınıf Android telefonda aynı parlaklık, ağ, ses kaydı ve 20 dakikalık senaryoyla önce G0, sonra görsel katman açık sürüm ve kapalı sürüm karşılaştırılmalı.

1. **Görsel onay.** Dört çizimden birini seç. Ön ve üç çeyrek görünümde göz, çene ve saç kontrolü. Onaydan önce APK değişmez.
2. **Ölçümlü çizim.** Başlangıçta 22 bin, orta düzeyde 45 bin, güçlü profilde 80 bin noktayı dene. Görünen yüzeyde 30 kare/sn, yüzde 95 kare süresi en fazla 40 ms. Beklemede 12–15 kare/sn, simgede en fazla 8, görünmeyen yüzeyde sıfır çizim. Isınma veya kare kaybında önce çözünürlük, sonra parçacık, sonra parıltı düşürülsün. Perfetto ve Android GPU Inspector ile ölç. G0’a göre ek süreç PSS hedefi en çok 48 MiB, 20 aç-kapat sonunda sürekli büyüme yok. APK artış hedefi en çok 4 MiB. Konsept panosu APK’ya girmeyecek.
3. **Ses.** On ardışık Türkçe tur, araya girme, Bluetooth ve hoparlör değişimi. Oynatma başlangıcı ile yüz tepkisi farkı p95 en çok 100 ms. Kesmede 150 ms içinde nötr yüz. İzin reddinde yazılı sohbet sürmeli. Gerçek çıkış yoksa başarı gösterilmemeli.
4. **Eşzamanlılık.** Araştırma sırasında ağ kes, yerel görev ekle, paneli küçült, geri dön. Tek iş, tek kayıt, tek bildirim. Geciken yanıt yanlış durumu ezmemeli. Ekran döndürme, klavye, %130 yazı boyutu ve dar pencerede ana giriş erişilebilir kalmalı.
5. **Pil ve hata.** Aynı cihazda üç tekrar, Battery Historian veya güç sayaçlarıyla ortanca tüketim. 20 dakika için ek pil kaybı hedefi en çok 1 yüzde puanı. Grafik bağlamını kaybet, görüntüleyiciyi durdur ve depolama bütünlüğünü denetle. Hata halinde özellik bayrağıyla G0 görünümüne dön. Verileri silme, APK düşürme veya ana dala otomatik yayın yok.
6. **Sürüm.** Ses 25, süreklilik 25, performans 20, erişilebilirlik 15, görsel uygunluk 15 puan. Toplam en az 80/100, kritik hata sıfır ve fiziksel cihaz testleri tamamlanmış olmalı. Bu prototip için kararlılık puanı verilmedi.

## 6. Gerçek test kaydı

- Chromium önizlemesi hafif Canvas yolunu kullandı. İlk denemede shader programı değişkeninde kapsam hatası bulundu ve giderildi. İlk iç çerçeve önizlemesi boş kaldı. Boyutlandırılan tek yüzeyle değiştirildi.
- 390 × 844, 1280 × 800 ve 800 × 1280 CSS pikselinde ana kapsayıcı genişliği ve yüksekliği kaydırılabilir içerik boyutuna eşit ölçüldü. Gönder düğmesi 44 × 44. Bunlar fiziksel cihaz ölçümü değil.
- Akışı izle başlangıcı, görünüm değişimi, yüzen panel, küçültme, yeniden açma, büyütme denendi. Ayrı, genliği değişen 220 Hz WAV kaydıyla yerel ses durumu başladı. Aynı ışık öğesinin genişliği yaklaşık 201, 242, 309 piksel ölçüldü. Bu ölçüm fonem doğruluğu veya gecikme testi sayılmaz.
- Her iki GLSL programı Mesa EGL / OpenGL ES üzerinde derlenip bağlandı. WebGL çizimi gerçek Android GPU’sunda doğrulanmadı. Son sürükleme koordinatı ve ek hata yakalama düzeltmeleri sonrasında JS sözdizimi kontrolü yapıldı. Tarayıcıdaki bütün akış tekrar edilmedi.
- Fiziksel telefon/tablet, işletim sistemi üst katmanı, canlı mikrofon, Gemini Live, Türkçe ses, donanım performansı, kalıcı veri ve mevcut APK regresyonu sınanmadı. G0 kaynakları değiştirilmedi.

## Teknik kaynaklar

- [HONOR Pad 10](https://www.honor.com/tr/tablets/honor-pad-10/spec/) · [Android ısıl durum yönetimi](https://developer.android.com/games/optimize/adpf/thermal)
- [Three.js WebGLRenderer](https://threejs.org/docs/pages/WebGLRenderer) · [Filament](https://google.github.io/filament/)
- [Blender glTF](https://docs.blender.org/manual/en/4.1/addons/import_export/scene_gltf2.html) · [Web Audio örnekleme](https://developer.mozilla.org/en-US/docs/Web/API/AnalyserNode/getFloatTimeDomainData)
- [MediaPipe geometri kaynağı](https://github.com/google-ai-edge/mediapipe/tree/master/mediapipe/modules/face_geometry/data) · [Lisans](https://github.com/google-ai-edge/mediapipe/blob/master/LICENSE)

