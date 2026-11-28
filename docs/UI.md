# Arayüz sistemi

Ortak UI kit (ortak tasarım sistemi, 2026-11-28) Android'e uyarlandı: Sora başlık, 4'lük ölçek, kit köşe/hareket değerleri, 48 dp dokunma hedefi, tek eğri ailesi (ease-out; ease-in yok), reduced-motion. Kitin web'e özgü kısımları (CSS, palet, NumberFlow) alınmadı. Dinamik duvar kâğıdı vurgusu (API 31+) bilinçli korundu: uygulama ikonuyla aynı renk; sayfa başına tek vurgu = `primary`, kategori tonları yalnız ikon kutularında.

Hedef: "yerleşik, cilalı" his — az ama anlamlı hareket, tutarlı boşluk, açık/koyu tema. Her şey `app/src/main/java/app/kolay/app/ui/` altında; ekranlar yalnızca bu parçaları birleştirir.

## Parçalar
| Sınıf | Görev |
|---|---|
| `Palette` | Renk belirteçleri (açık/koyu). Android 12+'da vurgu ve nötr tonlar sistemin duvar kâğıdı paletinden (`system_accent1/2/3`, `system_neutral1/2`; uygulama ikonuyla aynı kaynak) gelir, öncesinde (API 29-30) ortak UI kit'in portal teması: sıcak nötrler + Claude turuncusu (#D97757 koyu / #B04F2C açık), hero degradesi turuncu → gece moru; açık temada her durak beyaz yazıyla ≥ 4.5:1. Ayrıca sabit **kategori tonları** (`Tone`: mavi, mor, yeşil, kehribar, gül, gök, turkuaz, kırmızı). Tema veya duvar kâğıdı değişince etkinlik yeniden kurulur. |
| `Ctx` | `host`, `a` (Activity), `p` (Palette), `nav`, `ui` (Handler), `io` (havuz), `dp()` |
| `Ui` | Metin/buton/yüzey fabrikaları, dokunma geri bildirimi, ortak hareket eğrileri ve yardımcıları |
| `Icon` | 24 birimlik ızgarada çizgi ikonlar (path); renk serbest, her boyutta keskin |
| `Nav` / `Screen` | Yığın + yönlü geçişler; kenardan kenara çizim: her sayfa çerçevesi sistem çubukları ve klavye kadar içeri itilir (`c.insets`). `edgeToEdge()` true dönen sayfa (ana sayfa) çubukların altına çizer ve boşluğu `onInsets()`'te kendisi verir; `darkStatusIcons()` durum çubuğu ikon rengini seçer. |
| `Sheet` | Alt sayfa (menü, onay, metin alanı, bilgi): tutamaçlı kart, aşağıdan yükselir. Uygulamadaki her diyalog budur; `AlertDialog` kullanma. |
| `Snack` (`Ui.toast` / `Ui.toastLong`) | Sayfanın altında ters renkli kısa mesaj; sistem `Toast`'u yerine bu kullanılır. |
| `Header` | Geri düğmesi + başlık + değişen alt başlık |
| `Arc`, `Bar`, `Toggle` | Dönen yay yükleyici, kayan ilerleme çubuğu, yaylı anahtar |

Hazır kalıplar (`Ui`): `label` bölüm etiketi · `card` kart · `input` metin alanı · `pair` iki eşit düğme · `bottomBar` alt eylem alanı ·
`state` boş/izin/hata ekranı (ikon rozeti + başlık + açıklama + isteğe bağlı düğme) · `busy` yükleniyor ekranı · `segmented` segmentli seçici ·
`flashCopied` düğme üstünde “Kopyalandı” onayı · `toneTile` degrade ikon kutusu (beyaz ikon, tonun renginde gölge) · `softTile` açık zeminli ikon kutusu ·
`ripple` dolgusuz dokunma dalgası (liste satırı) · `gradient` · `divider` · `stagger` kademeli giriş · `toast`. Yeni ekran bunları kullanır; aynı şeyi elle yeniden kurma.
Liste satırında gizli uzun basma yerine görünür bir son simge kullan (⋮ menüsü ya da "Konumu aç"; `FilesScreen.trailing`). Birden çok ayarı (sıra, görünüm, gizli) tek `Sheet`'te topla; seçenekler için `Ui.segmented`, açık/kapalı için `Sheet.toggle`.

## Renk belirteçleri
`bg` sayfa · `surface` kart · `surface2` girdi/ikincil düğme · `ink` ana metin · `muted` ikincil metin · `line` ayraç ·
`primary`/`onPrimary` vurgu · `primarySoft`/`onPrimarySoft` yumuşak vurgu (ikon kutuları, tonlu düğme) · `danger`/`dangerSoft`, `ok`/`okSoft`, `warn`/`warnSoft` ·
`track`/`thumb` anahtar (kapalı ray, düğme) · `scrim` kamera üstü koyu katman · `ripple` dokunma dalgası.
`video`/`onVideo`: video oynatıcının siyah zemini ve üstündeki denetimler/altyazı (iki temada aynı) · `heroA`/`heroMid`/`heroB` + `onHero`: ana sayfa başlık degradesi (vurgu → üçüncül ton; Namaz'ın "Sıradaki vakit" kartı ve sohbetteki kendi balonun da bunu kullanır) · `inverse`/`onInverse`: snackbar · `shadow`: açık temada gölge rengi.
`tone(i)` (ve onun açık hâli `softBg(i)`/`softFg(i)`): ikon kutuları için kategori tonları; sıra numarasıyla çağır ki komşu kutular farklı renkte olsun. Aynı şey hep aynı renk: ana sayfa grupları (Belgeler mavi, Sohbet mor, Dini yeşil, Araçlar kehribar, Dosyalar gök; bir grubun araç satırları grubun tonundan devam eder) ve dosya türleri (`Files.tone`: görsel gül, video/PDF kırmızı, ses kehribar, tablo yeşil, sunum kehribar, metin gök, arşiv mor, APK turkuaz).
Anlamsal renkler (`danger`, `ok`, `warn`) duvar kâğıdından etkilenmez.
Açık temada kartlar gölgeli, koyu temada ince çerçeveli (gölge koyuda okunmaz).

## Ölçü ve tipografi
- Köşe (`Ui.R_*`): kart 20 dp, düğme 14, girdi 14, ikon kutusu 14, çip 10. Sayfa kenar boşluğu `Ui.GUTTER` (16 dp); yan yana düğmeler arası `Ui.GAP` (10 dp); kartlar arası 12 dp.
- Düğme yüksekliği: alt eylem çubuğu `Ui.H_BAR` (56), içerik içi `Ui.H_BTN` (52), ikincil/hayalet ve kart içi `Ui.H_GHOST` (48). Dokunma hedefi ≥ 48 dp (`iconButton`, hero düğmeleri, dil çubuğu, widget boyut seçici).
- Yazı ölçeği (`Ui.T_*`): `T_DISPLAY` 28 (ana sayfa selamı) · `T_TITLE` 22 (sayfa başlığı, 800) · `T_HEAD` 18 (kart/sheet/durum başlığı, 700) · `T_BODY` 15 · `T_SUB` 13 (ikincil) · `T_CAP` 12 (etiket, 700 + harf aralığı). `Ui.text(c, metin, sp, renk, ağırlık)`: ≥ 18 sp ve ağırlık ≥ 600 olan metin otomatik **Sora** (`res/font/sora.ttf`, OFL, değişken ağırlık; ağırlık `wght` ekseniyle verilir: `setFontVariationSettings`), sayfa başlığında -0.015 em, rakamlar `tnum`; gövde sistem fontu. 12 sp altına inme (yalnız yoğun hava/kamera rozetleri istisna).
- Derinlik: açık temada yüzeyler 3 dp yükseltili ve gölgeleri renkli (`Ui.softShadow`, gri değil); koyu temada gölge yerine ince çerçeve.

## Hareket ilkeleri
Süreler `Ui.D_FAST` 120 (basma) · `Ui.D_MED` 180 · `Ui.D_SLOW` 240 ms (kit: basma 120 / hover 180 / diyalog 240); hiçbir geçiş 240 ms'yi aşmaz. `EXIT` de ease-out eğrisidir (kit `--ease-out`); ease-in kullanılmaz (dönen yükleyici gibi sürekli göstergeler hariç).

| Durum | Hareket | Süre / eğri |
|---|---|---|
| Sayfa girişi (push) | sağdan 48 dp kay + belir; eski sayfa hafifçe geri çekilip solar | 240 / 180 ms, `EMPH` |
| Geri (pop) | tersi | 240 / 180 ms, `EMPH`/`EXIT` |
| Akış içi geçiş (replace) | çapraz solma + 0.97→1 ölçek | 240 ms |
| Liste girişi (`Ui.stagger`) | aşağıdan 14 dp yüksel + belir, öğeler arası 30 ms (ilk 8 öğe) | 240 ms, `EMPH` |
| Dokunma | 0.97'ye küçül, bırakınca geri (animasyonlar kapalıysa yalnız ripple + titreşim) | 120 / 180 ms `STD` |
| Alt sayfa (`Sheet`) | 48 dp aşağıdan yükselip belirir; kapanırken 120 ms'de iner | 240 ms `EMPH` |
| Snackbar | 12 dp yükselip belirir, 120 ms'de söner | 200 ms |
| Metin değişimi | sönüp 5 dp kayarak yeni metin belirir (`Ui.swapText`) | 90 + 150 ms |
| Geri bildirim | `performHapticFeedback` (seçim: CLOCK_TICK, onay: CONFIRM) | — |

Kurallar: animasyon bilgi taşır, süs değildir; sistem animasyon ölçeği otomatik uygulanır, animasyonlar kapalıysa (`Ui.motion()` false:
geliştirici seçeneği 0 ya da erişilebilirlikte "animasyonları kaldır") giriş/alt sayfa hareketleri atlanır, öğeler doğrudan son hâlinde görünür;
giriş animasyonları yalnızca `onShown()` içinde başlar (geri dönüşte tekrarlanmaz).

## Yeni görsel parça eklerken
1. Renk için `Palette`'e belirteç ekle (açık + koyu), sabit hex kullanma.
2. Ölçüleri `c.dp()` ile ver.
3. Etkileşimli ise `Ui.surface` (ripple + gölge) ya da liste satırında `Ui.ripple`, ve `Ui.press` kullan. Mesaj için `Ui.toast`, diyalog için `Sheet`.
4. İkon gerekiyorsa `Icon.Kind`'a path ekle (24'lük ızgara, 2 birim çizgi).
