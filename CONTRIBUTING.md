# Contributing to ANITA / Katkı rehberi

ANITA is developed iteratively as a voice-first Android personal assistant. Contributions should make a specific, reproducible improvement without regressing the existing device experience.

## Geliştirme akışı

1. Bir sorun veya yetenek için ayrı dal açın. Ana dalı doğrudan değiştirmeyin.
2. Hangi sürümde, hangi cihazda ve hangi komutla sorun çıktığını açıklayın. Gerçek kişisel kayıtlar yerine yapay test verileri kullanın.
3. Mevcut komutlar, görüntü ve gizlilik tercihlerini koruyun. Küçük, incelenebilir değişiklikler yapın.
4. [Derleme kuralları](CLAUDE.md) ve güncel [GitHub Actions](.github/workflows/) test adımlarını izleyin.
5. PR açıklamasında değişikliği, çalıştırılan testleri, cihazda henüz doğrulanmayan parçaları ve varsa gizlilik etkisini belirtin.

## Test ortamı

- Android 8+ hedefi, SDK 35 / Build Tools 35.0.0, JDK 21
- Java komut fixture testleri, JS sözdizimi ve davranış testleri
- İmzalı paket kontrolü ve Honor Pad gibi gerçek Android cihazlarda ayrı kullanım testi

Otomatik test sonucu ile fiziksel cihaz kabulünü birbirine karıştırmayın. Bilinen eski JS davranış testi sorunları [CLAUDE.md](CLAUDE.md)'de listelenmiştir.

## Security and privacy

Never commit credentials, signing keys, real user notes, personal screenshots or API tokens. Use only synthetic test data. See [SECURITY.md](SECURITY.md). ANITA source code is licensed under [Apache-2.0](LICENSE). Preserve existing third-party licenses and notices; do not assume that the software license grants permission to use the ANITA or WHİTE AI trademarks.
