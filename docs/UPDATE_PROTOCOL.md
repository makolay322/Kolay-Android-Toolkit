# Güncelleme protokolü

Kolay tek bir APK'dır ve GitHub Releases'ten güncellenir. **2026.12.01'den beri Kolay kendini güncellemez**: güncellemeyi yalnızca ayrı
**Kolay Hub** uygulaması bulur, doğrular ve kurar (sahibinin kararı). Bu depo yalnızca Release'i ve imzalı `manifest.json`'u üretir.

## Yayın içeriği
Her GitHub Release (etiket `v<versionName>`, örn. `v2026.12.01`) iki dosya taşır:

| Dosya | Amaç |
|---|---|
| `Kolay.apk` | Uygulamanın kendisi (`app.kolay`), release keystore ile imzalı |
| `manifest.json` | Kolay Hub'ın okuduğu açıklama + ECDSA imzası |

Kolay Hub şu sabit adresi sorgular (GitHub "latest" yönlendirmesi, API anahtarı/kota gerekmez):
`https://github.com/makolay322/Kolay-Android-Toolkit/releases/latest/download/manifest.json`

## `manifest.json`
```json
{
  "versionCode": 100, "versionName": "2026.12.01",
  "size": 10765450,
  "sha256": "<Kolay.apk SHA-256, küçük harf hex>",
  "signature": "<base64(DER ECDSA-SHA256 imza), Kolay.apk baytları üzerinde>",
  "url": "https://github.com/makolay322/Kolay-Android-Toolkit/releases/download/v2026.12.01/Kolay.apk",
  "api": 5,
  "shellVersionCode": 100, "shellVersionName": "2026.12.01", "shellSize": 10765450,
  "shellSha256": "<aynı>", "shellSignature": "<aynı>", "shellUrl": "<aynı>"
}
```
- Kolay Hub ve eski Kolay sürümleri (1.014–1.056, kendi güncelleyicileri vardı) yalnızca ilk altı alanı okur. Eski sürümler
  bu yolla 2026.12.01'i bir kez kendileri kurar; ondan sonra güncelleme Kolay Hub'dan gelir.
- `api` ve `shell*` alanları **eski kurulumlar** içindir (kabuk ≤ 1.013, iki APK düzeni). Onların güncelleyicisi `api` 5 > 4 görünce modül
  indirmez, "daha yeni bir kabuk gerektiriyor" der ve `shell*` alanlarıyla Ayarlar'da “Kabuğu indir ve yükle” düğmesini açar; bu düğme
  aynı `Kolay.apk`'yı kurar. Böylece eski kurulumlar tek dokunuşla yeni düzene geçer. Kaldırmak için o sürümde kalan cihaz olmamalı.
- **Depo adı (`kolay` → `Kolay-Android-Toolkit`):** yönlendirme yoktur; manifest ve indirme bağlantıları yalnızca yeni adı kullanır. Adı değişmeden önceki sürümler (≤ 1.026) yeni bağlantıyı kabul etmez; onlar bir kez elle yüklenmelidir. 1.027 hem eski hem yeni öneki tanır.
- `signature` **dosya baytlarını** imzalar (manifest alanlarını değil). `versionCode` APK'nın içinde olduğundan imzalı veriye dahildir.

## Cihaz tarafı (Kolay Hub)
Kolay Hub, kurmadan önce SHA-256'yı, ECDSA imzasını (aşağıdaki açık anahtarla), paket adını (`app.kolay`), `versionCode`'u (manifestle aynı,
yüklüden büyük) ve imza sertifikasını (yüklü uygulamayla aynı) denetler. Ayrıntılar Kolay Hub'ın kendi deposundadır.
Kolay'da güncelleme kodu, ayarı, bandı ya da arka plan işi yoktur; ilk açılışta eski güncelleyicinin artıkları (`files/update/`,
`cache/update.download`, `updates` tercihleri, iş kimlikleri 4711/4712, bildirim kanalları `updates`/`update_done`) silinir (`MainActivity.cleanupLegacy`).

## Anahtarlar
- **Güncelleme imzası:** ECDSA P-256. Özel anahtar `~/.kolay/update_key.pem` (depo dışı) + Secret `UPDATE_KEY_PEM`. Açık anahtar `tools/update_public_key.b64` (X.509 DER, base64); Kolay Hub aynı anahtarı tanır. `tools/release.sh` imzalayan anahtar bu dosyayla uyuşmazsa yayınlamaz.
- **APK imzası (Android):** `~/.kolay/release.keystore` + Secret'lar. Her sürüm aynı anahtarla imzalanmalı; yoksa Android güncellemeyi reddeder.
- Rotasyon ve kaza durumları: [OPERATIONS.md](OPERATIONS.md).

## İmza komutu (referans)
```bash
openssl dgst -sha256 -sign ~/.kolay/update_key.pem Kolay.apk | base64 | tr -d '\n'
```
Açık anahtar üretimi: `openssl ec -in ~/.kolay/update_key.pem -pubout -outform DER | base64 | tr -d '\n'`.
