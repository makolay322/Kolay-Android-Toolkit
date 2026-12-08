<p align="center"><img src="docs/assets/banner.svg" alt="Kolay Android Toolkit" width="100%"></p>

<p align="center">
  <a href="https://github.com/makolay322/Kolay-Android-Toolkit/releases/latest"><img alt="Son sürüm" src="https://img.shields.io/github/v/release/makolay322/Kolay-Android-Toolkit?label=son%20s%C3%BCr%C3%BCm&color=1596B0"></a>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Tek APK" src="https://img.shields.io/badge/tek-APK-A64DB8">
  <img alt="Güncelleme imzalı" src="https://img.shields.io/badge/g%C3%BCncelleme-ECDSA%20imzal%C4%B1-4C6FD9">
</p>

<p align="center">
  <a href="#-araçlar">Araçlar</a> ·
  <a href="#-kurulum">Kurulum</a> ·
  <a href="#%EF%B8%8F-nasıl-çalışır">Nasıl çalışır</a> ·
  <a href="#-güvenlik">Güvenlik</a> ·
  <a href="#-geliştirme-ve-işletme">Geliştirme</a> ·
  <a href="CHANGELOG.md">Sürüm notları</a>
</p>

> **Kolay**, telefonda çalışan kişisel bir araç kutusudur: belge tarama, OCR, PDF düzenleme ve okuma, dosya/Samba yöneticisi, medya oynatıcı, helal sorgu, namaz vakitleri, kıble, QR ve dahası — tek APK (Android 10+).
> Yeni sürümleri açılışta ve arka planda GitHub'dan denetler, **imzasını doğrular** ve kendini günceller.

<p align="center"><a href="https://github.com/makolay322/Kolay-Android-Toolkit/releases/latest"><b>⬇ Kolay.apk'yı indir</b></a></p>

## ✨ Araçlar

| Araç | Ne yapar |
|---|---|
| **Belgeler & Desk** | Tek belge akışı: sayfalar **kameradan** (her zaman dikey, otomatik kenar algılama ve sabit çekim), **galeriden** ya da **Wi-Fi tarayıcıdan** (eSCL / AirScan; yalnızca yerel ağ, TOFU HTTPS sabitleme) gelir. Kırpma, döndürme, filtrelerden sonra üç çıktı: **Kaydet** (PDF / JPEG), **Metne çevir** (cihaz içi OCR: `deu`/`tur`/`eng`, isteğe bağlı cilalama) ve **Tıbbi rapor** (kişisel veriler cihazda maskelenir). **Desk notları**: kullanıcının Ayarlar'da tanımladığı kendi HTTPS Desk sunucusuna not ekleme/görüntüleme (uygulamada gömülü adres/parola yok). |
| **PDF düzenle & okuyucu** | Sayfa ızgarasında sürükleyerek sıralama, 90° döndürme, silme, PDF birleştirme ve galeriden görüntü ekleme; yerleşik **tam ekran PDF okuyucu** (hızlı kaydırma tutamacı, çift sayfa, Normal/Sepya/Gece görünümü, içerik özetine göre kaldığı yerden devam). |
| **Belge Görüntüleyici** | Salt okunur görüntüleyici (“Birlikte aç”): PDF, Word (`.docx`), Excel (`.xlsx`), PowerPoint (`.pptx`), metin/CSV ve isteğe bağlı indirilebilir eklentiyle eski `.doc`/`.xls`/`.ppt`. Belge internete çıkmaz. |
| **Dosyalar & Samba** | Yerel dosya yöneticisi, **Samba (SMB 2/3, yerel ağ ve Tailscale)** istemcisi, ZIP sıkıştırma/açma ve “Kolay'a kaydet” paylaşım hedefi. **Yerleşik görüntüleyici/oynatıcılar:** resim görüntüleyici (yakınlaştırma, kaydırma, animasyonlu GIF/WebP) ve video/ses akış oynatıcısı (altyazı ve kaldığı yerden devam dahil). |
| **Helal Sorgu** | Barkoddan (Open Food Facts) ya da etiket fotoğrafından içindekileri alır, Hanefi ölçütleriyle *helal / haram / şüpheli* değerlendirmesi yapar. |
| **Cuma Mesajı** | Diyanet'in *Hadislerle İslâm* eserinden seçilmiş 252 hadisten biriyle kare/5:3 Cuma görseli üretir; kaydet / paylaş. |
| **Namaz Vakitleri** | Konuma göre vakitler (Diyanet *asr-ı evvel* açıları), geri sayım, vakit hatırlatıcıları ve yeniden boyutlandırılabilir ana ekran widget'ı. Konum kayıtlıysa ana ekran kartı Open-Meteo üzerinden yerel hava durumu ve 24 saatlik tahmini de gösterir. |
| **Kıble** | Kayıtlı namaz konumu ve pusula sensörüyle kıble yönü (manyetik sapma düzeltmeli); hizalanınca titreşir. |
| **Uygulama Güncelle** | Mağaza dışı kurulan uygulamalar için APKMirror + APKPure ya da LiteAPKs üzerinden yeni sürüm denetimi ve doğrulamalı kurulum. |
| **YouTube Özeti** | Paylaşım menüsünden açılan açılır pencere veya bağlantıyla YouTube video transkriptinden Türkçe özet. |
| **Fotoğraf Sıkıştır** | Seçilen fotoğrafın %90 kaliteli JPEG kopyasını `Pictures/Kolay`'a kaydeder. |
| **QR Kod** | Hızlı QR okuma (Hızlı Ayarlar kutucuğu dahil) ve metin/Wi-Fi/vCard QR kodu oluşturma. |

### Üç Tema
Ayarlar → **Tema** üzerinden kalıcı olarak seçilebilir: **Takımyıldız** (varsayılan, gece moru), **Sıcak gece** ve **Kağıt atlas** (açık tema, serif başlıklar).
Yeni araç eklemek: [docs/ADDING_A_TOOL.md](docs/ADDING_A_TOOL.md).

## 📲 Kurulum

1. [Releases](https://github.com/makolay322/Kolay-Android-Toolkit/releases/latest) sayfasından **`Kolay.apk`** dosyasını (`arm64-v8a`, başlatıcı adı: **Android Toolkit**) indirip kurun.
2. Uygulamayı aç → **Ayarlar** → isteğe bağlı olarak *Gemini API anahtarı* (yalnızca OCR cilalama, özet ve helal değerlendirmesi için) veya kendi *Desk* adres/parolanı gir → **Kaydet**.
3. Uygulama her açılışta (5 dk aralıkla) ve 6 saatte bir arka planda yeni sürümü denetler; doğrulanan güncelleme uygulama ekranda değilken kendiliğinden kurulur.

> [!NOTE]
> **1.026 veya daha eski** kurulumlar depo adı değiştiği için kendiliğinden güncellenemez; son sürümü bir kez elle kurmanız yeterlidir, ayarlar ve anahtarlar korunur.

> [!TIP]
> API anahtarı ve Desk parolası yalnızca telefonda, Android Keystore ile şifreli tutulur. Bu depoda **hiçbir sır veya özel sunucu adresi yoktur**.

## ⚙️ Nasıl çalışır

```
 main'e push (kod) ──► GitHub Actions (release.yml) ──► Release vX: Kolay.apk + manifest.json
                 derle · keystore ile imzala ·            │  (SHA-256 + ECDSA imzası)
                 ECDSA güncelleme imzası                  ▼
 Telefon: açılış (5 dk) & 6 sa iş ──► manifest.json ──► indir · doğrula ──► PackageInstaller ile kur
```

- **`app.kolay.app`**: arayüz ve tüm araçlar.
- **`app.kolay.shell`**: açılış, güncelleyici, şifreli anahtar deposu (`SecretStore`), namaz motoru/widget ve paylaşım hedefleri.

## 🔒 Güvenlik

- **Doğrulanmış güncellemeler:** GitHub Release varlıkları sahibinin ECDSA P-256 anahtarıyla imzalanır; uygulama SHA-256, ECDSA imza ve APK sertifikası eşleşmeden kurulum yapmaz.
- **Tıbbi OCR gizliliği:** Bulut cilalaması seçilirse kişisel veriler cihazda maskelenir; metinler kalıcı saklanmaz.
- **Yerel ağ kısıtlaması:** Tarayıcı ve Samba bağlantıları yalnızca RFC/Tailscale özel ağ adreslerine kısıtlıdır; yedekleme (`allowBackup`) kapalıdır.

Tam model: [SECURITY.md](SECURITY.md).

## 🛠 Geliştirme ve işletme

| Konu | Doküman |
|---|---|
| Mimari, açılış akışı, araçların iç işleyişi | [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) |
| Güncelleme protokolü ve manifest biçimi | [docs/UPDATE_PROTOCOL.md](docs/UPDATE_PROTOCOL.md) |
| Derleme, kurulum, test | [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) |
| Sürüm çıkarma, anahtarlar, geri alma, olay müdahalesi | [docs/OPERATIONS.md](docs/OPERATIONS.md) |
| Yeni araç ekleme | [docs/ADDING_A_TOOL.md](docs/ADDING_A_TOOL.md) |
| Arayüz sistemi | [docs/UI.md](docs/UI.md) |
| Geliştirici kuralları | [CLAUDE.md](CLAUDE.md) |
| Sürüm notları | [CHANGELOG.md](CHANGELOG.md) |

## ⌨️ Hızlı komutlar

```bash
./gradlew :app:assembleRelease     # APK; JDK 17 + Android SDK gerekir
tools/release.sh [sürümAdı]        # elle sürüm (normalde main'e push yeterli)
```

## 📄 Lisans

Bu deponun kendi kaynak kodu için henüz bir lisans seçilmemiştir; seçilene kadar tüm hakları saklıdır. Üçüncü taraf bileşenler ve lisansları için [NOTICE.md](NOTICE.md) dosyasına bakın.

---
<p align="center"><img src="docs/assets/logo.svg" alt="Ko" width="90"><br><sub>Kolay · <a href="NOTICE.md">üçüncü taraf bileşenler</a> · <a href="SECURITY.md">güvenlik</a></sub></p>
