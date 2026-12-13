<p align="center"><img src="docs/assets/banner.svg" alt="Kolay Android Toolkit" width="100%"></p>

> **This project is retired and archived.** Its features now live in focused apps, installed and updated through [Kolay Hub](https://github.com/makolay322/kolay-apps): **Kolay Scan** (documents, OCR, PDF), **Kolay Dosyalar** (files, Samba, media), **Kolay Prayer** (prayer times, Qibla, halal check, Friday message), **Kolay QR**, **Kolay Haber** and more. See the [app catalog](https://github.com/makolay322/makolay322). Existing releases stay available; no further updates will be published.


<p align="center">
  <a href="https://github.com/makolay322/Kolay-Android-Toolkit/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/makolay322/Kolay-Android-Toolkit?label=latest%20release&color=1596B0"></a>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Single APK" src="https://img.shields.io/badge/single-APK-A64DB8">
  <img alt="ECDSA signed updates" src="https://img.shields.io/badge/updates-ECDSA%20signed-4C6FD9">
</p>

<p align="center">
  <a href="#-tools">Tools</a> ·
  <a href="#-installation">Install</a> ·
  <a href="#%EF%B8%8F-how-it-works">How it works</a> ·
  <a href="#-security">Security</a> ·
  <a href="#-development-and-operations">Development</a> ·
  <a href="CHANGELOG.md">Changelog</a>
</p>

> **Kolay** is a personal on-phone utility toolkit: document scanning, OCR, PDF editing and reading, file/Samba manager, media player, halal ingredient check, prayer times, Qibla, QR, and more — in a single APK (Android 10+).
> It checks GitHub at launch and in the background for new versions, **verifies their signature**, and updates itself.

<p align="center"><a href="https://github.com/makolay322/Kolay-Android-Toolkit/releases/latest"><b>⬇ Download Kolay.apk</b></a></p>

## ✨ Tools

| Tool | What it does |
|---|---|
| **Documents & Desk** | Unified document flow: pages come from the **camera** (always portrait, auto edge detection and steady capture), **gallery**, or a **Wi-Fi scanner** (eSCL / AirScan; local network only, TOFU HTTPS pinning). After cropping, rotating, and filters, three outputs: **Save** (PDF / JPEG), **Convert to text** (on-device OCR: `deu`/`tur`/`eng`, optional polishing), and **Medical report** (personal data masked on-device). **Desk notes**: add/view notes on your own HTTPS Desk server configured in Settings (no address/password embedded in the app). |
| **PDF editor & reader** | Drag-to-reorder page grid, 90° rotation, deletion, PDF merging, and adding images from the gallery; built-in **fullscreen PDF reader** (fast-scroll thumb, two-page view, Normal/Sepia/Night modes, resume where you left off by content hash). |
| **Document Viewer** | Read-only viewer (“Open with”): PDF, Word (`.docx`), Excel (`.xlsx`), PowerPoint (`.pptx`), text/CSV, and legacy `.doc`/`.xls`/`.ppt` via an optional downloadable plugin. Documents never leave the device. |
| **Files & Samba** | Local file manager, **Samba (SMB 2/3, LAN and Tailscale)** client, ZIP compress/extract, and “Save to Kolay” share target. **Built-in viewer/players:** image viewer (zoom, pan, animated GIF/WebP) and video/audio stream player (with subtitles and resume playback). |
| **Halal Check** | Fetches ingredients from a barcode (Open Food Facts) or label photo and evaluates *halal / haram / doubtful* status using Hanafi criteria. |
| **Friday Message** | Generates a 5:3 Friday image from 250 hadiths rendered from public-domain classical Arabic collections (Bukhari, Muslim, Nawawi's Forty); save or share. |
| **Prayer Times** | Location-based prayer times (Diyanet *asr-ı evvel* angles), countdown, prayer reminders, and a resizable home screen widget. When a location is saved, the home card also shows local weather and a 24-hour forecast via Open-Meteo. |
| **Qibla** | Qibla direction using the saved prayer location and compass sensor (with magnetic declination correction); vibrates when aligned. |
| **App Updater** | Checks for new versions and performs verified installs via APKMirror + APKPure or LiteAPKs for sideloaded apps. |
| **YouTube Summary** | Turkish summary from a YouTube video transcript via a popup opened from the share sheet or a pasted link. |
| **Compress Photo** | Saves a 90%-quality JPEG copy of the selected photo to `Pictures/Kolay`. |
| **QR Code** | Quick QR scanning (including a Quick Settings tile) and text/Wi-Fi/vCard QR code generation. |

### Three Themes
Persistently selectable under Settings → **Theme**: **Takımyıldız** (Constellation, default, night purple), **Sıcak gece** (Warm Night), and **Kağıt atlas** (Paper Atlas, light theme with serif headings).
Adding a new tool: [docs/ADDING_A_TOOL.md](docs/ADDING_A_TOOL.md).

## 📲 Installation

1. Download and install **`Kolay.apk`** (`arm64-v8a`, launcher name: **Android Toolkit**) from [Releases](https://github.com/makolay322/Kolay-Android-Toolkit/releases/latest).
2. Open the app → **Settings** → optionally enter a *Gemini API key* (used only for OCR polishing, summaries, and halal evaluation) or your own *Desk* address/password → **Save**.
3. Updates come through the separate **Kolay Hub** app, which verifies each release (SHA-256, ECDSA signature, package, version, signing certificate) before installing. Since 2026.12.01 the app no longer updates itself; versions are named `YYYY.MM.NN`.

> [!NOTE]
> Installations at **1.026 or older** cannot self-update because the repository name changed; install the latest release manually once—your settings and keys are preserved.

> [!TIP]
> The API key and Desk password are stored encrypted solely on your phone with Android Keystore. This repository contains **no secrets or private server addresses**.

## ⚙️ How it works

```
 push to main (code) ──► GitHub Actions (release.yml) ──► Release vX: Kolay.apk + manifest.json
                 build · sign with keystore ·                │  (SHA-256 + ECDSA signature)
                 ECDSA update signature                      ▼
 Phone: launch (5 min) & 6h job ──► manifest.json ──► download · verify ──► install via PackageInstaller
```

- **`app.kolay.app`**: UI and all tools.
- **`app.kolay.shell`**: launcher, updater, encrypted key store (`SecretStore`), prayer engine/widget, and share targets.

## 🔒 Security

- **Verified updates:** GitHub Release assets are signed with the owner's ECDSA P-256 key; the app will not install without matching SHA-256, ECDSA signature, and APK certificate.
- **Medical OCR privacy:** If cloud polishing is chosen, personal data is masked on-device; texts are never stored persistently.
- **Local network restriction:** Scanner and Samba connections are restricted to RFC/Tailscale private network addresses; backups (`allowBackup`) are disabled.

Full model: [SECURITY.md](SECURITY.md).

## 🛠 Development and operations

| Topic | Document |
|---|---|
| Architecture, launch flow, tool internals | [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) |
| Update protocol and manifest format | [docs/UPDATE_PROTOCOL.md](docs/UPDATE_PROTOCOL.md) |
| Building, installing, testing | [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) |
| Releasing, keys, rollback, incident response | [docs/OPERATIONS.md](docs/OPERATIONS.md) |
| Adding a new tool | [docs/ADDING_A_TOOL.md](docs/ADDING_A_TOOL.md) |
| UI system | [docs/UI.md](docs/UI.md) |
| Developer rules | [CLAUDE.md](CLAUDE.md) |
| Changelog | [CHANGELOG.md](CHANGELOG.md) |

## ⌨️ Quick commands

```bash
./gradlew :app:assembleRelease     # APK; requires JDK 17 + Android SDK
tools/release.sh [versionName]     # manual release (normally pushing to main is enough)
```

## 📄 License

Licensed under the [MIT License](LICENSE). See [NOTICE.md](NOTICE.md) for third-party components, font licensing (`sora.ttf` under OFL-1.1), and hadith translation attribution.

---
<p align="center"><img src="docs/assets/logo.svg" alt="Ko" width="90"><br><sub>Kolay · <a href="NOTICE.md">third-party components</a> · <a href="SECURITY.md">security</a></sub></p>
