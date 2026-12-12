# İşletme

## Bağımsız çalışma (bilgisayara bağlı olmadan)
Yayın hattı tamamen GitHub'dadır; hiçbir makine gerekmez:
- **Düzenle:** github.com'da dosyayı aç → kalem, ya da `.` tuşu (web editör) / Codespaces. Yerel kurulum gerekmez.
- **Yayınla:** `main`'e commit. `app/**`, `gradle/**` veya `tools/release.sh` değiştiyse `release.yml` derler, imzalar, `vX` Release'ini (`Kolay.apk` + `manifest.json`) yayınlar. Sürüm numarası son manifestten türetilir, depoya geri yazılmaz. Elle tetik: Actions → *release* → *Run workflow*.
- **Doğrula:** Actions'ta `build` ve `release` yeşil olmalı; telefonda Kolay Hub'da denetle.
- **Eski Release temizliği:** Actions → *purge-releases* (elle).
- **Gereken Secret'lar:** `UPDATE_KEY_PEM`, `KEYSTORE_B64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` (Settings → Secrets and variables → Actions). Keystore Secret'ları eksikse `release` işi durur (imzasız/farklı imzalı APK telefondaki kurulumun üzerine yüklenemez).
- **Yerelde ne kaldı:** yalnızca anahtar yedeği (`~/.kolay`, parola yöneticisi/şifreli disk) ve APK'yı telefona ilk kez kurmak. Yerel `tools/release.sh` acil durum yedeğidir.
- **Dikkat:** Release/anahtar iş akışlarını (`.github/workflows/`) ve `tools/release.sh`'ı değiştiren her commit'i dikkatle incele; Secret'ları bunlar kullanır. `main` dalını korumalı tut (2FA).

## Anahtarlar
Asıl kaynak **depo dışında**, `~/.kolay/` (izin 700); CI için kopyaları GitHub Secrets'ta durur. **GitHub Secrets yalnızca yazılır, geri okunamaz**: yerel dosyalar yedeksiz kaybolursa tek kopya CI'da kalır ve elinize geri gelmez. Aşağıdakileri **yedekle** (şifreli taşınabilir disk / parola yöneticisi).

| Dosya | Ne işe yarar | Kaybolursa |
|---|---|---|
| `release.keystore` + `keystore.properties` | APK imzası | Telefondaki uygulamanın üzerine yüklenemez; kaldırıp yeniden kurmak gerekir (veri/ayarlar gider). |
| `update_key.pem` | Güncellemelerin ECDSA imzası (Kolay Hub doğrular) | Kolay Hub yeni sürümü kabul etmez; yeni anahtarı tanıyan Kolay Hub gerekir. |

Yeni makinede: dosyaları aynı konuma kopyala, `chmod 700 ~/.kolay && chmod 600 ~/.kolay/*`, `keystore.properties` içindeki `storeFile` yolunu düzelt.

İlk üretim (sıfırdan):
```bash
mkdir -p ~/.kolay && chmod 700 ~/.kolay && cd ~/.kolay
openssl ecparam -name prime256v1 -genkey -noout -out update_key.pem
PW=$(openssl rand -hex 16)
keytool -genkeypair -keystore release.keystore -alias kolay -keyalg RSA -keysize 3072 -validity 36500 \
        -storepass "$PW" -keypass "$PW" -dname "CN=Kolay"
printf 'storeFile=%s/release.keystore\nstorePassword=%s\nkeyAlias=kolay\nkeyPassword=%s\n' "$HOME/.kolay" "$PW" "$PW" > keystore.properties
openssl ec -in update_key.pem -pubout -outform DER | base64 | tr -d '\n'   # → tools/update_public_key.b64 (ve Kolay Hub)
```

## Sürüm yayınlama
**Otomatik (varsayılan):** `main`'e `app/**` (ya da Gradle dosyaları, `tools/release.sh`) değişikliği push et → `.github/workflows/release.yml`
sırayla: gizli anahtar taraması → keystore'u geçici dosyaya açar → APK'yı derler ve imzalar → `UPDATE_KEY_PEM` ile ECDSA imzası atar →
imzayı yayından önce doğrular (ve anahtarın `tools/update_public_key.b64` ile aynı olduğunu) → `vYYYY.MM.NN` Release'i (`Kolay.apk` + `manifest.json`) açar.
Sürüm **durumsuzdur**: bir sonraki `versionCode`/`versionName`, son yayınlanan manifest'ten türetilir (`versionCode` +1; ad `2026.12.01 → 2026.12.02`, yeni ayda `YYYY.MM.01`, UTC), depoya commit geri yazılmaz.
Yalnızca doküman değişiklikleri sürüm üretmez. Zorla: GitHub → Actions → *release* → *Run workflow* (veya `gh workflow run release`).

**Elle (yedek):** `main` push edilmiş ve ağaç temizken
```bash
tools/release.sh      # veya: tools/release.sh 2026.12.05  (sürüm adı; verilmezse bu ayın sıradaki numarası)
```
Aynı betik yerelde `~/.kolay` anahtarlarını kullanır. Aynı anda ikisi çalışırsa ikinci "release vX already exists" der; sorun değil.

Sürüm adı `YYYY.MM.NN` biçimindedir (NN = o aydaki kaçıncı sürüm), etiket `vYYYY.MM.NN`; 2026.12.01'den önce `1.NNN` idi. Cihazlar sürümü Kolay Hub üzerinden alır (1.014–1.056 kurulumlar 2026.12.01'i bir kez kendi güncelleyicileriyle kurar).
Yayından sonra: `curl -sL .../releases/latest/download/manifest.json` ile kontrol et ve CHANGELOG'u güncelle.

**Eski düzenden geçiş:** kabuk ≤ 1.013 cihazlar manifestteki `api: 5` ve `shell*` alanları sayesinde Ayarlar'da “Kabuğu indir ve yükle”
düğmesini görür; bu, yeni tek APK'yı kurar. Bu alanları üreten satır `tools/release.sh`'tadır; eski kurulum kalmayana dek kaldırma.

**Secret kurulumu / yenileme** (bir kez; değer ekrana yazılmaz):
```bash
gh secret set UPDATE_KEY_PEM < ~/.kolay/update_key.pem
# APK imzası (keystore) için:
base64 -i ~/.kolay/release.keystore | gh secret set KEYSTORE_B64
# storePassword, keyAlias, keyPassword değerleri ~/.kolay/keystore.properties içindedir:
gh secret set KEYSTORE_PASSWORD   # KEY_ALIAS ve KEY_PASSWORD için de aynısı
```
Keystore Secret'ları 2026-10-31'de yüklendi; `release.yml` bunları kullanıp APK'yı CI'da imzalar (anahtar geçici dosyaya açılır, iş sonunda silinir).
Anahtar rotasyonunda yeni anahtarı aynı komutla yükle (bkz. aşağıdaki rotasyon adımları).

## Geri alma (kötü sürüm yayınlandı)
Cihazlar `versionCode` düşürmez; bu yüzden **düzeltme ileriye doğrudur**:
1. `git revert <kötü commit>` (veya eski kodu geri getir) → `tools/release.sh` → versionCode daha yüksek, kod eski/sağlam.
2. Kötü sürümü almış cihazlar düzeltme sürümünü normal yoldan alır. **Otomatik geri dönüş yoktur**: Kolay Hub düzeltmeyi kurar (Kolay açılışta çökse bile, çünkü güncelleme Kolay'ın içinde çalışmaz); olmazsa Release'teki `Kolay.apk` elle yüklenir (veriler kalır). Bu yüzden `build` yeşil olmadan push etme.
3. İstersen kötü GitHub Release'ini sil (`gh release delete vN --yes`); `latest` bir öncekine döner. Ama cihaza inmiş kopyayı etkilemez, bu yüzden 1. adım şart.

## Anahtar rotasyonu (planlı)
1. Yeni ECDSA anahtarı üret; açık anahtarını önce **Kolay Hub**'a ekle (eskisini silmeden) ve Kolay Hub'ın o sürümünü cihazlara ulaştır.
2. Sonra `update_key.pem`'i (ve GitHub Secret `UPDATE_KEY_PEM`'i) yenisine çevir, `tools/update_public_key.b64`'ü yeni açık anahtarla değiştir.
3. Bir sonraki Kolay Hub sürümünde eski açık anahtarı çıkar.

## Anahtar ele geçirilirse / kaybolursa (olay müdahalesi)
**Şüphe varsa güncellemeleri durdur:** GitHub hesabında 2FA'yı doğrula, yetkisiz Release var mı bak (`gh release list`), şüpheli olanları sil.
- `update_key.pem` ele geçirildi: saldırgan geçerli imzalı sahte güncelleme üretebilir (APK yine keystore ile imzalı olmak zorundadır). Yeni anahtar üret, Kolay Hub'dan eski anahtarı **çıkar** ve yalnızca yenisini tanıyan Kolay Hub sürümü yayınla; `tools/update_public_key.b64`'ü güncelle. Eski anahtara güvenen Kolay Hub kalmayana dek risk sürer.
- `release.keystore` ele geçirildi: sahte "güncelleme" APK'sı aynı imzayla yüklenebilir. Yeni keystore + yeni `applicationId` ile yeni kurulum gerekir; eskiyi kaldır.
- Kayıp (çalınma yok): yukarıdaki "Kaybolursa" tablosu.
- API anahtarı sızdıysa: sağlayıcı konsolundan iptal et/yenile, telefonda Ayarlar'dan yenisini gir (depoyu etkilemez).

## Depo ayarları (GitHub)
- Hesapta **2FA zorunlu** olmalı; depo erişimi yalnızca sahibinde.
- `main` dalı için "force push yasak / silme yasak" koruması önerilir (Settings → Branches).
- Secret scanning ve push protection (public depoda varsayılan) açık kalsın.
- Release'leri yalnızca `release.yml` veya `tools/release.sh` üretmeli; elle yüklenen dosya imzasız olacağı için cihazlarca reddedilir.

## Eski sürümleri temizleme
Yeni sürüm yayında olduğu doğrulandıktan sonra: GitHub → Actions → *purge-releases* → *Run workflow* (veya `gh workflow run purge-releases`). Son Release ve `office-plugin-*` ön-sürümleri dışındakilerin hepsini ve etiketlerini siler; geri alınamaz. Önce silme: cihazlar `latest` adresini kaybeder.

## Eski Office eklentisi (`office-plugin-N`)
Görüntüleyicinin `.doc/.xls/.ppt` okuyucusu APK'da değil, bu depodaki **sabit etiketli bir ön-sürümde** durur (`office-plugin-1`, varlık `kolay-office-plugin.dex`). Bu Release hiçbir zaman *latest* olmamalı ve silinmemeli: `tools/release.sh` ve uygulamanın güncelleme denetimi yalnızca `releases/latest` adresini okur (ön-sürüm *latest* olamaz), *purge-releases* `office-plugin-*` etiketlerini atlar. Yeni eklenti: `tools/office-plugin/build.sh` → çıkan boyut + SHA-256'yı `OfficePlugin.java`'ya yaz, **yeni** etiketle (`office-plugin-2`, eskisi eski sürümler için kalsın) `gh release create office-plugin-2 build/office-plugin/kolay-office-plugin.dex --prerelease --latest=false` ile yayınla, sonra uygulamayı yayınla. Yayınlanmış bir eklenti varlığını yerinde değiştirme: özet tutmaz, cihazlar reddeder.
