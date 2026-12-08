# Third-Party Components and Attribution

This repository's own source code is licensed under the [MIT License](LICENSE). Third-party libraries, fonts, and data assets remain under their respective licenses below.

## Third-Party Components

| Component | License | Usage |
|---|---|---|
| [Tesseract OCR](https://github.com/tesseract-ocr/tesseract) | Apache-2.0 | On-device OCR engine |
| [Tesseract4Android](https://github.com/adaptech-cz/Tesseract4Android) | Apache-2.0 | Android JNI bindings for Tesseract (`tesseract4android-openmp:4.8.0`) |
| [LLVM libomp](https://openmp.llvm.org/) | Apache-2.0 WITH LLVM-exception | OpenMP runtime bundled with `tesseract4android-openmp` |
| [tessdata_fast `deu`, `tur`, `eng`](https://github.com/tesseract-ocr/tessdata_fast) | Apache-2.0 | German, Turkish, and English OCR models. Not bundled in the APK; downloaded on first use from pinned commit `87416418657359cb625c412a48b6e1d6d41c29bd` with size and SHA-256 verification (`app.kolay.shell.TessData`). |
| [Leptonica](http://www.leptonica.org/) | BSD-2-Clause | Image processing library bundled with Tesseract4Android |
| [PdfBox-Android 2.0.27.0](https://github.com/TomRoush/PdfBox-Android) | Apache-2.0 | PDF page editing. Font, CMap, and text-table assets (LiberationSans, AFM, Adobe CMaps) are excluded from the APK because page operations do not use them. |
| [Apache POI 4.1.2](https://poi.apache.org/) (`poi`, `poi-scratchpad`) + Commons Codec, Commons Collections4, Commons Math3, SparseBitSet | Apache-2.0 | Legacy `.doc`/`.xls`/`.ppt` viewer. Not bundled in the APK; downloaded on demand as an R8-shrunk single dex from the `office-plugin-1` release with size and SHA-256 verification (`app.kolay.shell.OfficePlugin`, built by `tools/office-plugin/build.sh`). |
| [ZXing (`com.google.zxing:core:3.5.3`)](https://github.com/zxing/zxing) | Apache-2.0 | QR code and barcode decoding/encoding |
| [SMBJ (`com.hierynomus:smbj:0.15.0`)](https://github.com/hierynomus/smbj) | Apache-2.0 | SMB 2/3 client for local-network file access |
| [Bouncy Castle (`org.bouncycastle:bcprov-jdk18on`, `bcpkix-jdk18on`, `bcutil-jdk18on`)](https://www.bouncycastle.org/) | MIT (Bouncy Castle License) | Cryptographic provider used transitively by SMBJ |
| [MBassador (`net.engio:mbassador`)](https://github.com/bennidi/mbassador) | MIT | Event bus used transitively by SMBJ |
| [asn-one (`com.hierynomus:asn-one`)](https://github.com/hierynomus/asn-one) | Apache-2.0 | ASN.1 encoding/decoding used transitively by SMBJ |
| [SLF4J API (`org.slf4j:slf4j-api`)](https://www.slf4j.org/) | MIT | Logging facade used transitively by SMBJ |
| [Sora](https://github.com/googlefonts/sora) (`app/src/main/res/font/sora.ttf`) | SIL Open Font License 1.1 (OFL-1.1) | Display typeface used for UI headings; `sora.ttf` remains licensed under OFL-1.1 |

## Hadith Renderings

The Turkish hadith renderings in `app/src/main/assets/hadiths.tsv` are this project's own, machine-assisted translations created directly from public-domain classical Arabic hadith texts (*Sahih al-Bukhari*, *Sahih Muslim*, and *an-Nawawi's Forty Hadith*) and reviewed for standalone clarity. They are not copied from any third-party Turkish translation or publication.
