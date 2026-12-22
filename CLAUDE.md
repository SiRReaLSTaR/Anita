# ANITA
Android uygulaması; kaynak `visual-lab/`. Aşağıdaki komutlar depo kökünden çalışır.

## Derleme ve test
- JS sözdizimi: `cd visual-lab && for f in tul.js app.js float-avatar.js; do node --check "$f"; done`
- JS testleri: `cd visual-lab && node tests/float-avatar.cjs; node tests/gemini-routing.cjs`
- Java testleri (JDK gerekir): en son `.github/workflows/anita-release-0NN.yml` içindeki "Test and build unsigned APK" adımı
- APK: `ANITA_UNSIGNED=1 ANITA_RELEASE=1 bash visual-lab/android-test/build.sh /tam/yol/cikti.apk`
  Gerekenler: `ANDROID_HOME` (android-35, build-tools 35.0.0), `ANITA_WAKE_DEPS`, `ANITA_WAKE_MODEL`

## İmzalı APK
1. Özellik dalında sürümü yükselt (`build.sh`, `AndroidManifest.xml`, `ui`; `index.html` `build.py` ile üretilir), commit'le, onayla push'la.
2. Son iş akışını `anita-release-0NN.yml` olarak kopyala; sürümü ve `ref:` değerini o commit'in SHA'sı yap.
3. Dosyayı onayla main'e ekle: push derlemeyi başlatır. APK `ANITA-X.Y.Z-signed` çıktısında 3 gün kalır.
4. İndirip SHA256 ve sertifikayı doğrula. Tablet testinden sonra, onayla main'e birleştir ve kaynak commit'i `vX.Y.Z` etiketle.

## Kurallar
- Force yok. Onaysız push yok. Bir iş, bir dal.
- main'e doğrudan kod yok (tek istisna: sürüm iş akışı dosyası).

## Bilinen kırık testler
- `tests/float-avatar.cjs` (assert: beklenen 1, gelen 0) ve `tests/gemini-routing.cjs` (`approved is not defined`). CI bunları çalıştırmıyor.
