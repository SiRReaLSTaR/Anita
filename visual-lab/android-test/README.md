# ANITA Lab Android test builds

Use JDK 21, Android SDK platform 35, Build Tools 35.0.0, Python 3, Bash and zip. From the repository root run `bash visual-lab/android-test/build.sh`. Set `ANDROID_HOME` and provide the existing ANITA Lab PKCS12 keystore (`ANITA_TEST_KEYSTORE`, alias `anita-lab`) and the file containing its password (`ANITA_TEST_PASS_FILE`) as absolute paths.

Keep the dedicated test keystore and password file access-controlled and out of Git, build outputs, and shared artifacts. Use the same key for each test update. The script refuses to build without it and does not replace it. Never use this test key for production distribution. A maintained, protected backup is required before moving signing to another machine.

APK 0.4.2 uses `com.white.anita` and version code 6. An installed 0.4 or 0.4.1 signed with a temporary key must be removed once before installing the new test-signed build. Uninstalling erases local app data. For later updates keep the same package and signer and increase the version code.

<details>
<summary>Archived WHİTE visual prototype notes</summary>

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

# WHİTE Lab 0.1.0 • 21 Aralık 2026

Görsel deneme ayrı bir Android paketine alındı. G0 ve kayıtlarına erişmez. Yerel içerik, kullanıcı onaylı ses düzeyi denemesi, ses dosyası seçimi ve uygulama içi simge vardır. İnternet, arka plan ve diğer uygulamaların üstüne çizim izni yoktur. Dört görünüm aynı WHİTE yüzünün tasarım seçenekleridir.

Android SDK 35 ve JDK 21 ile ANDROID_HOME tanımlandıktan sonra bash build.sh çalıştırılır. Her derlemede geçici test sertifikası üretilir. Yeni test kurulumu gerekiyorsa sadece WHİTE Lab kaldırılmalıdır.

İlk dağıtım 2.830.947 bayt. SHA-256 91525e67de28fb7ab23f724735b1ae80466f527c8e7ba0b31daf4786dbc7f37c. V2/V3 imzası, hizalama ve arşiv kontrol edildi. APK içinden alınan HTML ile Chromium WebGL denemesinde 390×844, 1280×800, 800×1280 ölçülerinde dört görünüm, simge ve panele dönüş denendi. Android kurulum, cihaz mikrofonu, dosya seçici, geri tuşu ve akıcılık henüz doğrulanmadı.

</details>
