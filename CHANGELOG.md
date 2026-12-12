# Değişiklik günlüğü

Biçim: [Keep a Changelog](https://keepachangelog.com/tr/). Sürümler `main`'e push ile otomatik yayınlanır
(görünen sürüm `YYYY.MM.NN`, 2026.12.01'den önce `1.NNN`; dahili `versionCode` her yayında +1 olur ve kullanıcıya gösterilmez).

## Depo adı
- Depo `kolay` adından **`Kolay-Android-Toolkit`** olarak değişti; güncelleme adresleri yönlendirmesiz yeni adı kullanır. Uygulama başlığı (başlatıcı etiketi ve ana sayfa) da bu ad oldu. **1.026 ve öncesi kurulumlar kendiliğinden güncellenemez; son sürüm APK'sı bir kez elle yüklenmeli** (ayarlar ve anahtar korunur). Paket adı (`app.kolay`) ve `Kolay.apk` dosya adı aynı kaldı.
- Eski yayın notları sadeleştirildi.

## 2026.12.01 ve sonrası (sürüm adı `YYYY.MM.NN`)
### Değişti — 2026.12.01
- **Güncellemeler yalnızca Kolay Hub'dan:** Uygulama içi kendi kendini güncelleme kaldırıldı (açılış denetimi, 6 saatlik arka plan işi, ana sayfadaki "Yeni sürüm hazır" bandı, Ayarlar → Güncelleme bölümü, güncelleme bildirimleri). Yeni sürümleri ayrı **Kolay Hub** uygulaması doğrulayıp kurar; Release ve imzalı `manifest.json` aynı kalır. Ayarlar → Hakkında'da sürüm görünmeye devam eder.
- Eski güncelleyicinin artıkları (indirilmiş APK, durum tercihleri, zamanlanmış işler, bildirim kanalları) ilk açılışta silinir.
- Sürüm adı artık `YYYY.MM.NN` (o ayın kaçıncı sürümü). "Uygulama Güncelle" ve "Dosyalar → APK'lar" ile başka uygulamaların APK'larını kurma değişmedi. Cihazda denenmedi.

## 1.001 ve sonrası (numaralandırma yeniden başladı)
### Değişti — 1.054
- **Dosyalar:** "Büyük dosyalar" artık sayfanın en altında (Son eklenenler'in altında, "Depolama araçları"); son eklenenler 6 satır + "Tümünü göster". Samba sunucuları 3 sütunlu karo ızgarası (görünür ⋮ menüsü + uzun basınca Düzenle/Sil), yeni sunucu simgesi.
- **APK'lar:** sekme geçişi takılması giderildi, arama çubuğu, sistem uygulamaları parça parça listelenir, satırın tamamı dokunulur.
- **Desk:** çok satırlı not girişi (Enter yeni satır), yenile eylemi, not satırlarında ⋮ (aç/kopyala/sil).
- **Görüntüleyici:** tüm belge türlerinde ⋮ (Birlikte aç, Paylaş). **Ayarlar:** otomatik güncelleme kapalıyken Wi-Fi satırı etkisiz; alt başlık güncellendi. **YouTube:** özet metni seçilebilir.
- **Tema/erişilebilirlik:** Kağıt atlas'ta serif başlık aralığı korunur; dolu vurgu düğmelerinde dış çizgi yok; simge düğmesi 48 dp daire; 48 dp dokunma hedefleri; Kağıt atlas ana sayfa saat şeridi koyu camla okunur; resim/oynatıcı hata sayfası koyu kalır; sayfa geçişleri sistem "animasyonları kapat" ayarına uyar. Cihazda denenmedi (derleme + lint).
### Değişti — 1.053
- **Açılışta güncelleme denetimi:** Uygulama her açılışta (en az 5 dk aralıkla) `manifest.json` denetimi yapar; arka plandaki 6 saatlik `UpdateJob` döngüsü korunur.
- **README ve geçmiş temizliği:** `README.md` mevcut özelliklerle (üç tema, yerleşik medya/resim görüntüleyiciler, PDF okuyucu, Tailscale Samba, Desk notları) güncellendi; yerel/özel izler temizlendi.

### Yeni — 1.052
- **Üç tema** (Ayarlar → Tema; seçim kalıcı): **Takımyıldız** (gece moru, varsayılan), **Sıcak gece** (sıcak koyu + turuncu), **Kağıt atlas** (açık kâğıt, serif başlıklar). Renkler ortak UI kitinin `tema/tema.css` değerlerinden; duvar kâğıdı rengi artık kullanılmaz, sistemin açık/koyu ayarı yerine seçilen tema geçerlidir. Tema değişince sayfa yeniden kurulur ve Ayarlar açık kalır.
- **Yerleşik resim görüntüleyici:** Dosyalar'da (telefon ya da Samba) resme dokununca Kolay'da açılır: iki parmakla/çift dokunuşla yakınlaştırma, sürükleme, normal boyutta yana kaydırarak aynı klasördeki önceki/sonraki resim, hareketli GIF/WebP. Samba resmi önbelleğe (`cache/img-view/`) geçici kopyalanır; sonraki resimde ve sayfa kapanınca silinir. Açılamazsa "Birlikte aç".
- **Ses dosyaları** artık yerleşik oynatıcıda çalar (Samba'dan indirmeden akış, ileri/geri sarma, kaldığın yerden devam); video oynatıcı aynı.
- Diğer türler değişmedi (belgeler görüntüleyicide, gerisi "Birlikte aç"). Cihazda denenmedi (derleme + lint 0 hata).
### Değişti — 1.051
- **Desk notları:** "Çıkış yap" ve "Sil" düğmeleri kaldırıldı (not silme ve Desk oturumunu kapatma artık uygulamada yok; web arayüzünden yapılır). Uzun basış notu doğrudan açar.
- **Belge tarama her zaman dikey:** Kamera ekranı dikeye kilitlenir ve çekim hep dik kaydedilir; kamera ya da galeriden gelen sayfa yataysa dikey başlar. Gerekirse sonradan **Döndür** ile çevrilir. Kenar algılama ve OCR akışı aynı. Cihazda denenmedi.
### Yeni — Desk karosu
- **Desk** artık ana sayfada ayrı karo değil, **Belgeler**'in içinde bir satır (davranışı aynı): Desk adresini ve parolayı **sen girersin** (uygulamada hazır adres/parola yok; ikisi de Keystore'la şifreli, yalnızca bu cihazda). Giriş sonrası notları ekle / listele (dokun: kopyala, uzun bas: aç) ve Desk'i uygulama içinde aç (oturum açık gelir).
- Sonuç ekranındaki **Desk'e gönder** aynı adres/parolayı kullanır. Yalnızca HTTPS. Yanlış parola bir kez denenir, değiştirilene kadar tekrar denenmez; süresi dolan oturumda tek yeniden giriş yapılır. Cihazda denenmedi (sahte sunucuyla JVM sınaması).
Görünen sürüm adı 1.033'ten sonra **1.001**'den yeniden başladı. Dahili `versionCode` artmaya devam eder; 1.033 kurulu telefonlar 1.001'i normal güncelleme olarak alır. Eski Release'ler silindi.
### Yeni — PDF okuyucu
- **Tam ekran okuma:** Sayfaya tek dokunuş üst ve alt çubuğu (sistem çubuklarıyla birlikte) gizler/gösterir; kaydırmaya başlayınca kendiliğinden gizlenir. Çift dokunuşla yakınlaştırma aynen çalışır.
- **Hızlı kaydırma:** Sağ kenarda sürüklenebilir tutamaç; sürüklerken "Sayfa X / N" balonu çıkar, bir süre sonra kendiliğinden kaybolur.
- **Kaldığın yerden devam:** Son sayfa, sayfa içindeki konum ve yakınlaştırma dosya başına hatırlanır (anahtar dosya içeriğinden: boyut + ilk/son 64 KB'nin SHA-256 özeti; yol ya da ad saklanmaz). Aynı PDF telefondan, Samba'dan ya da başka uygulamadan açılsa da aynı yer bulunur. En çok 300 dosya; en eski kullanılan düşer.
- **Görünüm** (alt çubuk, ayar simgesi; seçimler kalıcı): dikey kaydırma ya da sayfa sayfa (yana kaydırarak), yatay ekranda çift sayfa (kapak tek), genişliğe/sayfaya sığdır, sayfa boşluğu, Normal/Sepya/Gece renk, elle parlaklık (yalnızca okuyucuda), ekranı açık tut, ekran yönü kilidi, ses tuşlarıyla sayfa çevirme.
- **Sayfalar:** Küçük resim ızgarası (dokununca o sayfaya gider). **İçindekiler:** Belgede yer imi varsa listelenir. Üst menüde **Sayfaya git** ve **Birlikte aç**.
- Sayfa sayfa modunda komşu sayfalar önceden çizilir; büyük dosyalarda eski bellek sınırlı sayfa önbelleği korunur.
- Metin arama eklenmedi: PdfBox'ın metin çıkarma kısmı yazı tipi verileriyle APK'yı ~1,6 MB büyütür, platformun arama desteği Android 15 ister.
- Cihazda denenmedi (derleme, lint 0 hata ve masaüstü JVM sınaması yapıldı).
### Düzeltme — PDF okuyucu
- **Çubuklar gizlenip açılırken sayfa sıçraması giderildi:** pencere çentik (kamera) alanına çizmeye devam eder ve tüm boşluklar çubuklar görünüyormuş gibi sabit ölçülerle verilir; döndürme/bölünmüş ekranda aynı sayfa ve sayfa içindeki yer korunur.
- Yakınlaştırma ve görünüm değişiminde sayfalar boş kalmaz (eski çizim, keskini gelene kadar gösterilir); kaydırırken her karede tüm ekranın yeniden yerleşimi önlendi.
- Erişilebilirlik: sayfalara ve sayfa göstergesine ekran okuyucu açıklaması, 48 dp dokunma hedefleri, animasyonlar kapalıysa düz atlama.
- Cihazda denenmedi (derleme ve lint 0 hata).
- **Yatay ekranda sayfa geçişindeki titreme giderildi:** genişliğe sığan iki büyük sayfa görüntüsü sayfa önbelleğine birlikte sığmıyordu; her biri çizilince diğerini önbellekten atıyor, o sayfa boş görünüp yeniden çiziliyordu (sonsuz döngü). Sayfa görüntüsü artık önbelleğe en az üç sayfa sığacak boyutla sınırlı (yatayda az bir keskinlik kaybı olabilir, dikeyde değişmez); sınıra takılan görüntü de her karede yeniden istenmiyor. Sayfa ölçüsü gerçekten değişmedikçe yeniden yerleşim yapılmıyor.
- Cihazda denenmedi (derleme ve masaüstü JVM sınaması).
### Yeni — Tam otomatik güncelleme
- **Ayarlar → Güncelleme:** "Otomatik güncelleme" (varsayılan açık) ve "Yalnızca Wi-Fi'da indir" (varsayılan açık) anahtarları. Açıkken yeni sürüm arka planda indirilir ve Kolay'ı kullanmadığın bir anda (çıktıktan ~2 dk sonra) kendiliğinden kurulur; Android 12+'da onaysız (APK elle kurulduysa ilk güncellemede Android bir kez onay isteyebilir), Android 10/11'de bildirimden tek dokunuşla onay.
- Dosya işi, açık Samba akışı veya sayfası olan bir tarama sürerken kurulum ertelenir.
- Yarıda kalan indirme kaldığı yerden sürer; indirilen dosya kurulumdan hemen önce yeniden doğrulanır.
- Güncellemeyi sen başlattıysan, kurulumdan sonra "Kolay güncellendi — yeniden açmak için dokun" bildirimi çıkar (Android arka plandan uygulama açmaya izin vermiyor).

### Yeni / Düzeltildi — Küçük kolaylıklar ve kalan riskler
- **Belge tarayıcı:** Kaydedilen PDF'nin yanında artık **Aç** düğmesi var: belge Kolay'ın görüntüleyicisinde açılır, geri tuşu kayıt ekranına döner.
- **Metne çevir:** Sonuç metninin bir kısmı (dosya numarası, tarih, telefon) seçilip kopyalanabilir. Tıbbi raporda yalnızca "Kopyala" düğmesi kopyalar, böylece pano kaydı hassas olarak işaretli kalır.
- **PDF düzenle:** Asıl dosyanın üzerine yazma yarıda kalır ve yeni dosya olarak kaydetmek de başarısız olursa, düzenlenmiş hâl bir kez daha asıl dosyaya yazılmayı dener. O da olmazsa düzenleme kaybolmaz: düzenleyici açık ve kaydedilmemiş olarak kalır, açık bir uyarı çıkar.
- **Dosyalar:** Hedefi silinmiş (kırık) bir kısayol bağlantısı doğrudan seçilip silinince artık gerçekten silinir (önceden sessizce atlanıyordu).
- **Birlikte aç:** Başka bir uygulamanın iç klasörüne giden `file://` bağlantısı yine açılmaz, ama artık ana ekrana sessizce dönmek yerine kısa bir açıklama gösterilir.
- Cihazda denenmedi (derleme, lint 0 hata ve masaüstü JVM sınaması yapıldı).

### Düzeltildi — Genel denetim (hatalar, güvenlik, kullanılabilirlik)
- **Güvenlik:** Android 12 ve öncesinde başka bir uygulama "Uygulama Güncelle"nin kurulum sonucu yayınını taklit edip Kolay'a kendi seçtiği bir ekranı açtırabiliyordu; artık yalnızca Kolay'ın kendi kurulum oturumundan gelen (rastgele belirteçli) sonuç işlenir. Başka uygulamadan gelen ve Kolay'ın özel klasörlerine işaret eden `file://` "Birlikte aç" bağlantıları açılmaz.
- **Dosyalar:** Klasöre giden bir kısayol bağlantısı (symlink) silinince artık yalnızca bağlantı silinir; hedef klasörün içeriği silinmez; kendine dönen bağlantılar içeren bir klasörü silmek takılmaz. Kopyalama sırasında çakışma sorusu ekranı kaybolursa (tema değişimi, bildirimden İptal) iş kuyruğu artık sonsuza kadar takılı kalmaz. Samba formunda "Yine de kaydet" yalnızca test edilen adres için geçerli; adres değişince yeniden denetlenir. Akışla açılan Samba bağlantılarından en uzun süredir okunmayanı düşer (oynayan video değil). "Kolay'a kaydet" sunucuya o an ulaşılamayınca hatırlanan Samba klasörünü silmez.
- **Güncelleme:** Arka plan güncellemesi bir Dosyalar işi (kopyalama/taşıma) sürerken kurulmaz (kurulum uygulamayı kapatıp işi yarıda keserdi); periyodik denetim telefon yeniden başlayınca da sürer. Paylaşım/YouTube açılır pencereleri kapanınca ana pencerenin "güncelleme hazır" bildirimi artık kopmaz.
- **Fotoğraf Sıkıştır:** Android 10–12'de izin hiç verilemiyordu (yalnızca Android 13+'ta olan izin isteniyordu); artık o sürümlerde depolama izni istenir. Kopya özgünden küçük çıkmazsa bunu söyler.
- **PDF düzenle:** Başka uygulamanın sağladığı dosyanın üzerine yazarken yazma yarıda kalırsa düzenleme kaybolmaz: yeni dosya olarak `Documents/Kolay`'a kaydedilir ve açıkça uyarılır.
- **Belge görüntüleyici:** Kasıtlı olarak çok derin iç içe tablo/grup içeren bir Word/Excel/PowerPoint dosyası uygulamayı çökertmez, "Belge açılamadı" gösterir.
- **Namaz vakitleri:** Android 10'da kayıtlı son konum yoksa konum artık bir kez isteniyor (önceden doğrudan "Konum alınamadı"); en çok 30 sn beklenir. Kayıtlı konumu elle güncellerken 10 dakikadan eski konum kullanılmaz.
- **Hata metinleri:** Cilalama, YouTube özeti, sohbet ve helal denetiminde internet yoksa / zaman aşımında / güvenli bağlantı kurulamazsa İngilizce sistem metni yerine Türkçe kısa mesaj çıkar.
- **Dokunma hedefleri:** Belge tarayıcıdaki "Otomatik" çipi, sayfa kartı düğmeleri (Döndür/Kırp/Sil), toplu filtre çipleri, widget saydamlık çipleri, Dosyalar iş çipi ve aramadaki "Durdur" en az 44 dp.
- Cihazda denenmedi (derleme, lint 0 hata ve masaüstü JVM sınaması yapıldı).

### Yeni — Video oynatıcı
- Dosyalar'da bir videoya dokununca artık **Kolay'ın kendi oynatıcısında** açılır (telefondaki dosyalar ve Samba'dakiler; Samba videosu indirilmeden akışla oynar). Oynatıcı telefonun kendi çözücülerini kullanır; telefonun desteklemediği bir biçimse açık bir mesaj ve **Birlikte aç** düğmesi çıkar. "Birlikte aç" menüsü eskisi gibi başka uygulamayla (Samba'da akışla) açar.
- Tam ekran (yön videoya göre döner, çıkınca eski hâline döner), oynarken ekran kapanmaz. Dokununca denetimler: oynat/duraklat, ilerleme çubuğu ve süre, ±10 sn, kilit, görüntü oranı (Sığdır / Doldur / Uzat), hız (0,5–2×), birden fazla ses parçası ya da altyazı varsa seçim. Hareketler: yatay kaydır = ileri/geri sar (hedef süre gösterilir), solda yukarı/aşağı = parlaklık (yalnızca oynatıcıda), sağda = ses, çift dokunma solda/sağda = 10 sn geri/ileri.
- Kaldığın yer hatırlanır ("Kaldığın yerden: …"); bitince ya da sona çok yakınsa unutulur. Dosya adı saklanmaz, yalnızca özeti (en çok 100 video).
- Videonun yanında aynı adlı `.srt` altyazı varsa (Samba'da da, 1 MB'a kadar) otomatik yüklenir; Türkçe karakterli eski (Windows-1254) dosyalar da doğru görünür.
- Uygulama arka plana geçince, kulaklık çıkarılınca ya da başka bir uygulama sesi alınca durur. Samba bağlantısı koparsa **Tekrar dene** kaldığın yerden sürdürür.
- Cihazda denenmedi.
### Yeni — Samba'daki büyük dosyalar indirilmeden açılır
- Ağdaki (Samba) video, ses ve diğer dosyalar artık **önce indirilmeden, akış olarak** açılır: dosyayı açan uygulama (ör. video oynatıcı) sunucudan gereken kısmı anlık okur; ileri sarma çalışır. "Önce indirilmeli" uyarısı kalktı. "Birlikte aç" her dosya için akışla açar. PDF/Office/metin gibi Kolay'ın kendi görüntüleyicisinin bütün olarak istediği belgeler eskisi gibi geçici indirilir (büyükse uyarı çıkar, uyarı artık bunu doğru anlatır). Bağlantı salt okunur, yalnızca o açılışa verilir; adreste parola ya da sunucu bilgisi yoktur. İndirme/kopyalama seçeneği aynen duruyor.
- Cihazda denenmedi.
### Yeni — Uzun işler arka planda, Samba'ya kaydetme
- Kopyalama, taşıma, silme, sıkıştırma gibi uzun işlerin ilerleme sayfasında **Arka planda sürdür** düğmesi var: sayfa kapanır, iş sürer ve Dosyalar ile klasör sayfalarında alt çubuğun üstünde durum çipi ("Kopyalanıyor · %42") görünür; çipe dokunursan sayfa yeniden açılır. İş bitince sayfa kendini yeniler. Çalışan bir iş varken başlatılan yeni iş sıraya girer ("Sırada: N"). Uygulama arka plandayken çıkan dosya çakışmalarında soru sorulmaz, iki dosya da saklanır.
- "Kolay'a kaydet" artık **Ağ** sekmesiyle kayıtlı Samba sunucularına da kaydedebilir (paylaşım ve klasör seçilir; tüm dosyalar izni gerekmez). Seçilen sunucu klasörü hatırlanır; sunucu silinmişse ya da ulaşılamıyorsa İndirilenler'e dönülür. Bağlantı ve kimlik hataları Türkçe mesajla gösterilir. Samba kuralları aynı: yalnızca SMB 2/3, yalnızca yerel ağ ve Tailscale.
- Cihazda denenmedi.
### Değişti — Dosyalar daha sade
- Seçim kipinde alt çubukta Kopyala, Taşı, Paylaş, Sil ve **Diğer** (yeniden adlandır, ZIP, özellikler…) durur; üstte yalnızca "Tümünü seç". Klasör menüsü: **Yeni…** (klasör ya da boş metin dosyası), **Sırala ve görünüm** (sıra, azalan, liste/ızgara, gizli dosyalar tek sayfada), yer imi. Aramada yazdıkça bu klasör süzülür; "Alt klasörlerde ara" satırı altklasörleri tarar, **Durdur** üstte. ZIP'e dokunmak dosyayı açar; "Başka klasöre çıkart…" seçim menüsünde. Özellikler'de "Yolu kopyala".
- Yapıştırma çubuğu kategori listelerinde ve Dosyalar ana sayfasında da görünür (ana sayfada "Klasör seç"). Ana sayfa: depolama, kategoriler, yer imleri, ağ, son eklenenler; yer imi ve sunucu satırlarında ⋮ menüsü, son eklenenlerde "Konumu aç" simgesi, "Yer aç · büyük dosyalar" iç depolama kartında, tek "Sunucu ekle" satırı. APK'lar iki sekme: APK dosyaları | Yüklü uygulamalar.
- Küçük resimler diskte de önbelleğe alınır (en çok 40 MB). "Kolay'a kaydet": kaydetme 2 sn'den uzun sürse de yeni dosyalar medya dizinine eklenir.
- Cihazda denenmedi.

### Eklendi — "Kolay'a kaydet" paylaşım hedefi
- Başka bir uygulamadan paylaşılan dosyalar (ya da metin, `.txt` olarak) paylaş menüsündeki **Kolay'a kaydet** ile telefondaki bir klasöre kaydedilir. Konum seçici yalnızca klasörleri gösterir (depolama birimleri, yer imleri, "Yeni klasör"); seçilen konum hatırlanır. Aynı adlı dosya varsa Dosyalar'daki gibi sorulur; boyut yazılırken ve sonunda doğrulanır, iptalde yarım dosya silinir.
- "Tüm dosyalara erişim" yoksa "İzin ver" ya da izinsiz "İndirilenler/Kolay'a kaydet" seçilebilir. Yalnızca `content://` kabul edilir; Kolay'ın kendi sağlayıcısı ve gelen adlardaki `/`, `..`, denetim karakterleri reddedilir.
- Cihazda denenmedi.

### Değişti — Cuma mesajı: görsel 5:3, cami yukarı kaydı
- Görsel 4:3'ten **5:3 yatay**a (1280×768) geçti: 4:3 yerleşim aynı kalır, alttan 192 px kırpılır. Hadis paneli, başlık, hilâller ve yıldızlar yerinde durur.
- Cami silueti kırpılmaz: 192 px yukarı kaydırıldı, tabanı yeni alt kenara oturur; üst kısmı panelin alt bölümünün arkasından soluk görünür.
- Cihazda denenmedi.

### Değişti — Cuma mesajı: 4:3 görsel, Diyanet kaynağından yenilenen hadisler
- Görsel kareden **4:3 yatay**a (1280×960) geçti. Hadis paneli ortalı ve geniş (0,80 × 0,60), çift çerçeveli, "HADÎS-İ ŞERÎF" etiketinin iki yanında ince süs çizgileri var. Cami silueti küçültülmeden panelin altındaki şeridi dolduruyor, minareler panelin yanlarında yükseliyor; başlık, hilâller ve yıldızlar şeritte kalıyor.
- Hadis listesi Diyanet'in "Hadislerle İslâm" sitesinden yeniden çekildi (274 → 252 hadis). Metinler kaynağa birebir döndü: yeniden yazılmış ya da iki çeviri karışmış kayıtlar düzeltildi, anlatıcı sözleri ve "x/y" seçenekli kayıtlar çıkarıldı, kaynak satırlarındaki kesme işaretleri düzeltildi. Çevirisi ağır ya da 300 karakterden uzun olanlar atıldı, aynı sitenin sade çevirili yeni hadisleri eklendi.
- Cihazda denenmedi.

### Değişti — Tıbbi rapor: ilaç listesi birleştirme, daha sıkı maskeleme ve ön temizlik
- **İlaç listesi:** Aynı ilaçlar hem taburcu ilaçlarında (Entlassungsmedikation) hem Medikationsplan'da varsa cilalama tek bir liste yazar; kaynaklar arasında doz/şema farkı varsa birini seçmez, ikisini de yazıp `[Abweichung: …]` ile işaretler (ör. biri 0-0-1, öteki 1-0-1 diyorsa).
- **Maskeleme:** "wohnhaft: Sokak No" (iki noktalı biçim) adresi; imza bloğunda yan yana birden fazla "A. Soyad" ve "Leitende Ärztin", "Funktionsoberarzt", "Physician Assistant", "Sektionsleiter" gibi görev satırlarının üstündeki isimler; "Name, Vorname: Soyad, Ad tarih" ve "für: …" (Medikationsplan) satırlarındaki isim ve "geb." yazmasa da doğum tarihi; bu doğum tarihinin önündeki isimler (sayfa başlığındaki kısa ön adlar dahil) artık sansürlenir.
- **Ön temizlik:** Aufnahme-/Fallnummer değeri satırdan çıkarılır, yalnız başına tekrar ettiği sayfa başlıklarında da ("[NAME], [GEBURTSDATUM], numara") silinir; satırın geri kalanı (ör. "stationär vom … bis …") kalır. Ayrıca "Für Rückfragen stehen wir Ihnen … zur Verfügung" türü iletişim cümleleri (yalnızca satırın tamamıysa), imza bloğundaki "Dr. med. A. [NAME]" ve tek başına görev satırları ("Chefarzt", "Leitende Ärztin"), "wohnhaft: [ADRESSE], [ORT]" ve "für: [NAME]" gibi yalnız sansürlü kimlik satırları atılır.

### Değişti — Tıbbi rapor: daha temiz cilalama, sayfa sırası korunuyor, daha sıkı maskeleme
- Cilalamadan önce metin cihazda ön temizlikten geçer: sayfa başı/sonundaki sayfa numaraları ("4/6", "Seite 2 von 3"), telefon/faks/e-posta/web satırları, banka, Geschäftsführung, USt-IdNr., Amtsgericht/HRB ve Fallnummer satırları, "Sehr geehrte…" selamlaması ve "Mit freundlichen Grüßen" kapanışı, her sayfada yinelenen hasta başlığı ("Pat.: [NAME], Geb.Dat. …") ve sayfaların çoğunda tekrarlanan üst/alt bilgiler atılır. Şüpheli satır silinmez; buluta giden metin kısalır.
- Cilalama istemi yeniden yazıldı: antet, adres blokları, iletişim kutuları, imza bloğu ve anlamsız OCR parçaları atılır; tanılar, anamnez, bulgular, laboratuvar (referans ve birimle), girişimler, epikriz, öneriler ve ilaçlar (dozuyla) aynen kalır. Kurtarılamayan tıbbi yer tahmin edilmez, `[unleserlich]` yazılır. Laboratuvar değerleri satır satır gelir: `Parameter | Tarih: Wert | Einheit | Referenzbereich`; ilaçlar tek satırda.
- **Sayfa sırası:** Çok sayfalı belgede sonuç sayfaları karışık sırada gelebiliyordu; neden, istemin modelden sayfaları yeniden dizmesini istemesiydi. Artık sıra taramadaki (Sayfalar ekranındaki) sıradır; yalnızca her sayfada tek ve farklı bir sayfa numarası okunursa ona göre dizilir. Model sırayı değiştirmez; yanıtta kalan `=== SAYFA n ===` satırları silinir.
- **Maskeleme:** "Soyad, Ad, geb.: tarih", "geb. am", "Geb.Dat." / "Geburtsdatum:" (OCR'ın "Geh Dat" okuması dahil) biçimlerindeki isim ve doğum tarihi artık sansürlenir (önceden "Betreff:" satırında ve sayfa altlığında kaçabiliyordu). Bulunan doğum tarihi belgenin her yerinde maskelenir; "Patientin Ad Soyad," ve imza bloğundaki "A. Soyad" + görev satırı ile "wohnhaft in …" adresi de maskelenir.

### Değişti — Belge tarayıcı: daha hızlı otomatik çekim, ekran kararmıyor
- Otomatik çekim için gereken sabit kalma süresi 0,8 sn'den **0,3 sn**'ye indi.
- Kamera ekranı açıkken telefon ekranı kendiliğinden kararmaz/kilitlenmez.

### Değişti — Belge tarayıcı: otomatik çekim, daha tutarlı kenar tespiti, OCR tüm sayfa
- **Otomatik çekim artık varsayılan olarak açık** (kamera ekranındaki düğmeyle kapatılabilir, seçim hatırlanır; deklanşör yine çalışır). Sayfa bulunup köşeler, görüntü ve (varsa) jiroskop yaklaşık 0,8 sn sabit kalınca kendiliğinden çeker; bu sırada çerçeve yeşile döner ve ortasında dolan bir halka görünür. Aynı sayfa iki kez çekilmez: sonraki çekim için sayfanın görüntüden çıkması ya da belirgin biçimde yer değiştirmesi gerekir.
- **Kenar tespiti çekilen fotoğrafın kendisinde** yapılır ve köşeler iki aşamada fotoğraf üzerinde inceltilir; canlı önizlemede bulunan çerçeve ipucu olarak kullanılır, ikisi uyuşmazsa fotoğrafın kenarlarına daha iyi oturan seçilir. Sonuç ayrıca denetlenir (dışbükey, yeterli alan, makul açı ve en-boy). Bulunamazsa önizleme çerçevesi, o da yoksa tüm fotoğraf kullanılır.
- Önizleme ile fotoğrafın en-boy oranı farklı olduğunda önizleme çerçevesi artık fotoğrafa doğru taşınıyor; sayfa 45° civarında durduğunda canlı çerçevenin köşeleri karışmıyor; tespit için küçültme artık blok ortalamasıyla yapılıyor (yazı gürültüsü daha az).
- **Kırp:** köşe tutulduğu yerden sürüklenir (parmağın altına sıçramaz); bir köşe komşusunun ötesine çekilirse bırakınca köşeler yeniden sıralanır (çapraz ya da aynalanmış çerçeve kalmaz).
- **Metne çevir** ve **Tıbbi rapor** artık kırpılmış sayfayı değil, her sayfanın kırpılmamış özgün fotoğrafının tamamını (gri tonlamalı) Tesseract'a gönderir; yanlış bir çerçeve metni kesemez. Aranabilir PDF'teki metin katmanı kaydedilen sayfayla hizalı kalsın diye kırpılmış sayfadan okunmaya devam eder.

### Düzeltildi — Gemini/YouTube geçici 503 hatası
- Gemini veya YouTube geçici olarak 500/502/503/504 dönerse istek bekleyip otomatik yeniden denenir (Gemini'de son denemede `gemini-flash-latest` modeli); hâlâ yoğunsa mesaj "Gemini şu an yoğun" olarak daha anlaşılır gösterilir.

### Düzeltildi — Büyük yazı tipinde taşma
- Sistem yazı boyutu çok büyük seçildiğinde yazılar düğmelere ve sabit yükseklikli satırlara sığmıyordu. Uygulama artık sistem yazı boyutunu en fazla 1,3 kata kadar uyguluyor; düğme etiketleri ise sığmazsa küçülüyor (en az 11 sp), kesilmiyor.

### Değişti — YouTube özeti paylaşım penceresi
- Başka uygulamadan "YouTube Özet" ile gönderilen bağlantı artık Kolay'ı açmaz: paylaşan uygulamanın üstünde alttan bir pencere olarak özet gösterilir; kapatınca (Kapat, dışına dokunma, geri) doğrudan paylaşan uygulamaya dönülür. Pencerede Kopyala ve Paylaş vardır.
- Özet istemi yeniden yazıldı: "Kısaca", "Ana noktalar" (tek fikirli kısa maddeler, önemli ifade kalın) ve "Akılda kalsın" bölümleri; selamlaşma/reklam atlanır, otomatik transkript hataları düzeltilir. Başlıklar, madde imleri ve kalın yazı hem pencerede hem uygulamadaki özet ekranında biçimli gösterilir; kopyalanan metin düz yazıdır.

### Değişti — Sade logo
- Ana sayfadaki animasyonlu logo ve arkasındaki koyu kutu kaldırıldı; yerine başlık renginde sabit, tek renkli “Ko” işareti.

### Değişti — PDF düzenleyicide görüntü sıkıştırma
- Eklenen görüntüler 300 dpi'ye küçültülüp %90 kaliteli JPEG olarak gömülür (PNG kayıpsız kalır); PDF'ler küçülür. Tarama sonrası PDF kaydı zaten A4 300 dpi / %90'dı.

### Değişti — Cuma görseli kare
- Cuma görseli yatay 2:1 yerine kare (1080×1080); hilaller başlığın hemen dışına yerleşir.

### Değişti — Cuma hadis yazısına üst sınır
- **Cuma Mesajı:** hadis yazısı en fazla 64 px (başlığın biraz üstü); kısa hadisler artık aşırı büyümez, uzun olanlar yine sığana kadar küçülür.

### Değişti — Daha küçük APK, Cuma görselinde daha küçük hadis paneli
- **APK ≈ 6,8 MB → ≈ 4,2 MB** (her güncelleme daha az indirir). Özellik kaldırılmadı:
  - PDF motorunun kullanılmayan yazı tipleri ve tabloları çıkarıldı (Adobe CJK CMap'leri, 14 standart yazı tipinin AFM ölçüleri, LiberationSans, glif listeleri, Unicode/Bidi tabloları; ≈ 1,6 MB). PDF düzenle yalnızca sayfa işlemleri yaptığı için bunları hiç okumaz.
  - Uygulama kodu (`classes.dex`) sıkıştırılmış olarak paketlenir (≈ 0,9 MB daha az indirme; kurulumda bir kez açılır).
  - Samba (smbj) ve PdfBox için geniş “hepsini tut” küçültme kuralları daraltıldı (≈ 0,1 MB).
- **Cuma Mesajı:** hadis paneli önceki alanının %75'ine indi (her kenar × 0,866: görselin ≈ %82'si genişlik, ≈ %75'i yükseklik), aynı merkezde; çevresinde desen görünür. Yazı yine panele sığan en büyük boyutta.

### Eklendi — PDF düzenle (sayfa işlemleri)
- **Belgeler → PDF düzenle**, Dosyalar'da PDF menüsü → **PDF düzenle** ve PDF görüntüleyicide kalem düğmesi: sayfalar ızgarada; basılı tutup sürükleyerek sırala, 90° döndür, sil, başka PDF ekle, galeriden görüntü sayfası ekle.
- Metin ve çizimler korunur (sayfalar resme çevrilmez); döndürme kayıpsız (`/Rotate`).
- Eklenen görüntü (ör. 300 dpi tarama) artık piksel boyutundan dev bir sayfa olmaz: komşu sayfanın kâğıt boyutunu (yoksa A4) alır, yatay görüntüde yatay; tam çözünürlükte, JPEG ise yeniden sıkıştırılmadan.
- Kayıt yeni dosya olarak (`ad_duzenlenmis.pdf`, aynı klasöre ya da `Documents/Kolay`) ya da onayla asıl dosyanın üzerine; parolalı PDF parola sorularak açılır (kayıt parolasız). Büyük dosyalar için geçici dosya tamponu, küçük resimler yalnızca ekrandaki sayfalar için.
- Yeni bağımlılık: PdfBox-Android 2.0.27.0 (Apache-2.0; APK ≈ 1,9 MB büyüdü).
- Düzeltme: PDF görüntüleyici PDF'leri açamıyordu (“Belge açılamadı”): yakınlaştırma katmanı arka plan iş parçacığında kurulurken hareket algılayıcıları çöküyordu.

### Değişti (1.009) — Arayüz yenilendi
- **Ana sayfa:** durum çubuğunun altına uzanan degrade başlık (selam, tarih, sıradaki namaz vakti ve kalan süre, dokununca Namaz Vakitleri; konum yoksa konum seçme kısayolu; yeni sürüm bildirimi de burada). Grup kartları başlığın alt kenarına biner; her grubun kendi rengi, degrade ikon kutusu ve köşede hafif ışıması var. Dosyalar kartı dahili depolamadaki boş yeri ve doluluk çubuğunu gösterir.
- **Ortak tasarım sistemi:** sabit kategori renkleri (gruplar ve dosya türleri hep aynı renkte), yazı ölçeği, köşe/süre belirteçleri, açık temada renkli yumuşak gölgeler, odaklanınca vurgu çerçeveli metin alanları. Tüm ekranlar aynı parçaları kullanır.
- **Kenardan kenara:** şeffaf durum ve gezinme çubukları; sayfalar çubuklar ve klavye kadar içeri itilir.
- **Dosyalar:** dosya türüne göre renkli ikonlar (görsel, video/PDF, ses, tablo, sunum, metin, arşiv, APK), satırlarda dokunma dalgası, seçimde yüzen işlem çubuğu. Boş sonuçlu bir listenin “Yükleniyor…”da takılı kalması düzeltildi.
- **Diyaloglar ve mesajlar:** tüm diyaloglar tutamaçlı, aşağıdan yükselen alt sayfa (sayfaya git dahil); sistem “toast”ları yerine sayfanın altında uygulamanın renginde kısa mesaj.
- **Sohbet:** boş ekran, degrade kendi balonların, yuvarlak giriş alanı. **Namaz Vakitleri:** sıradaki vakit kartı ana sayfayla aynı degradede.
- **Hareket:** geçişler 150–250 ms'ye kısaltıldı; sistemde animasyonlar kapalıysa hareketler atlanır.
- Düzeltme: Ayarlar'daki anahtar alanı yazılan anahtarı açık gösteriyordu; artık maskelenir.

### Eklendi (1.007) — Eski Office dosyaları (.doc / .xls / .ppt)
- Belge Görüntüleyici artık eski **Word (.doc)**, **Excel (.xls)** ve **PowerPoint (.ppt)** dosyalarını da açar. Okuyucu APK'yı büyütmemek için içinde değil: böyle bir dosya ilk açıldığında boyutu yazan bir ekran çıkar, **İndir**'e basınca bir kerelik eklenti (yaklaşık 1,5 MB) ilerleme çubuğuyla iner (iptal edilebilir) ve dosya hemen açılır.
- **.doc:** paragraflar, kalın/italik/altı çizili, başlıklar, madde işaretli ve numaralı listeler, tablolar (metin olarak). **.xls:** tüm görünür sayfalar, kayıtlı değerler (formül hesaplanmaz), tarih/sayı/yüzde Türkçe gösterimle. **.ppt:** her slayt için “Slayt N” başlığı altında metin kutuları ve madde işaretleri. Resim ve sayfa düzeni gösterilmez; .ppt içindeki tabloların metni henüz çıkmaz.
- Güvenlik: eklenti yalnızca GitHub'dan HTTPS ile iner; boyutu ve SHA-256 özeti uygulamaya gömülüdür, her yüklemeden önce yeniden denetlenir, tutmazsa silinir ve çalıştırılmaz. Belge cihazdan çıkmaz. **Ayarlar → Eklentiler → Eski Office eklentisini sil** ile kaldırılabilir.

### Eklendi (1.006) — Dosyalar: Samba (ağ paylaşımları)
- Dosyalar giriş sayfasında yeni **Ağ** bölümü: kayıtlı Samba sunucuları (ad, adres, isteğe bağlı port, kullanıcı/parola ya da misafir, isteğe bağlı etki alanı). Ekle, düzenle (basılı tut), sil. Kaydederken bağlantı denenir; olmazsa yine de kaydedilebilir.
- **Ağda ara:** mDNS (`_smb._tcp`) ve bu ağdaki 445 numaralı portun hızlı taranmasıyla sunucular bulunur; dokununca form adresle dolar.
- Sunucu açılınca paylaşımları listelenir (gizli `$` ve yönetim paylaşımları hariç; listeyi vermeyen sunucuda paylaşım adı elle eklenir). Paylaşımlar yerel klasörlerle aynı tarayıcıda gezilir: sıralama, arama, yeniden adlandır, sil, yeni klasör, ZIP.
- **Telefon ↔ sunucu kopyala/taşı** (pano artık kaynağını hatırlar): geçici ad, boyut doğrulaması, sonra yerine taşıma; taşımada kaynak ancak doğrulanmış kopyadan sonra silinir. Aynı paylaşımda taşıma tek adımda.
- Ağdaki dosyaya dokununca önbelleğe indirilir ve açılır (100 MB üstünde önce sorulur; kopyalar bir saat sonra silinir).
- **Uzun işlemler ekran kapalıyken de sürer** (yerel işlemler dahil): bildirimde ilerleme ve **İptal**; iş sürerken telefon ve Wi-Fi uyumaz.
- Protokol: SMB 2.0.2 – 3.1.1; sunucu isterse imzalı, SMB 3'te şifreli. **SMB1 desteklenmez** (açık mesaj). Bağlantı sunucu başına tek, ekranlar arasında paylaşılır; kopan ya da uzun süre boşta kalan bağlantı bir kez kendiliğinden yeniden kurulur.
- Güvenlik: yalnızca **yerel ağ adreslerine** bağlanılır (genel adres açık bir Türkçe mesajla reddedilir); parola Android Keystore ile şifreli saklanır; kimlik bilgisi ve dosya içeriği loga yazılmaz.
- Dosyaya dokununca (yerel ya da ağdaki) PDF, Word, Excel, PowerPoint, metin ve CSV artık uygulamanın kendi **Belge Görüntüleyici**'sinde açılır; diğer türler ve “Birlikte aç” yine sistem seçicisiyle.
- Yeni bağımlılık: `smbj` (BouncyCastle, mbassador, asn-one, slf4j-api ile).

### Eklendi (1.005) — Belge Görüntüleyici
- Yeni, salt okunur **Belge Görüntüleyici**: başka uygulamalarda “Birlikte aç” listesinde **Belge Görüntüleyici** olarak çıkar (PDF, Word, Excel, PowerPoint, metin, CSV). Ana sayfada kartı yok; geri tuşu dosyayı açan uygulamaya döner.
- Hız önce: dosya arka planda okunur, ilk sayfa/ilk paragraflar/ilk satırlar hazır olur olmaz gösterilir, kalanı akarak gelir; yalnızca ekrandaki kısım çizilir.
- **PDF:** dikey kaydırma, sayfalar yalnızca görünürken çizilir (bellek sınırlı önbellek), iki parmakla / çift dokunuşla yakınlaştırma (yakınlaşınca daha keskin yeniden çizim), “3 / 12” göstergesi; dokununca sayfaya git. Parolalı PDF için açık bir uyarı.
- **Word (.docx):** paragraflar, kalın/italik/altı çizili/üstü çizili, başlık boyutları, madde işaretli ve numaralı listeler, basit tablolar, belge içindeki görseller.
- **Excel (.xlsx):** sayfa sekmeleri, hızlı çizilen hücre ızgarası (sabit sütun harfleri ve satır numaraları, iki yönlü kaydırma, yakınlaştırma), dokunulan hücrenin tam değeri altta; yalnızca kayıtlı değerler (formül hesaplanmaz), tarih/sayı/yüzde gösterimi.
- **PowerPoint (.pptx):** her slayt kendi en-boy oranında; metin kutuları ve resimler yaklaşık yerlerinde, kaydırarak slayttan slayta, “Slayt 3 / 12” göstergesi.
- **Metin / CSV:** düz metin (UTF-8, UTF-16 ya da Türkçe Windows kodlaması kendiliğinden), CSV basit tablo olarak (virgül, noktalı virgül ya da sekme).
- Eski **.doc / .xls / .ppt** dosyaları için şimdilik “Eski Office biçimi” bilgisi çıkar (ileride eklenecek destek için tek bir giriş noktası hazır).
- Güvenlik: ağ kullanılmaz, belge içeriği log'a yazılmaz; sıkıştırma bombasına karşı girdi boyutu ve görsel sayısı sınırlı; bozuk dosyada çökme yerine anlaşılır bir hata ekranı.

### Eklendi (1.004) — Dosyalar
- Ana sayfada yeni, tam genişlikte **Dosyalar** kartı: yerel dosya yöneticisi.
- Giriş sayfası: depolama alanları (doluluk çubuğuyla), kategoriler (**Görseller, Videolar, Sesler, Belgeler, İndirilenler, APK'lar**), son 30 günde eklenen dosyalar, **yer imleri** (basılı tut: kaldır).
- Klasör gezme: üstte tıklanabilir yol çubuğu, **liste / ızgara** görünümü, sıralama (ad, tarih, boyut, tür; artan/azalan), gizli dosyaları göster/gizle, geri tuşu üst klasöre çıkar, görsel ve videolarda küçük resim. Binlerce dosyalı klasörler arka planda listelenir.
- Arama: yazdıkça bu klasörde süzer; “Alt klasörlerde de ara” açıkken alt klasörleri de tarar (durdurulabilir).
- İşlemler: basılı tutunca çoklu seçim, tümünü seç, **kopyala / taşı → Buraya yapıştır**, yeniden adlandır, sil (onaylı, kalıcı), yeni klasör, paylaş, birlikte aç, özellikler (klasör boyutu arka planda hesaplanır), **ZIP sıkıştır / çıkart**.
- Uzun işlemler ilerleme çubuğuyla, iptal edilebilir. Aynı adlı öğede sorulur: **Değiştir / Atla / İkisini de tut** (klasörde *Birleştir*), istenirse hepsine uygulanır.
- Veri kaybı yok: dosya önce gizli geçici adla yazılır, boyutu doğrulanır, sonra yerine konur; birimler arası taşımada kaynak ancak doğrulanmış kopyadan sonra silinir; ZIP içinden klasör dışına yazmaya çalışan girdiler reddedilir.
- İzin: Android 11+'da “Tüm dosyalara erişim” (açıklama + ayarlar düğmesi), Android 10'da depolama izni. Dosya içerikleri hiçbir sunucuya gönderilmez.

### Değişti (1.003) — Cuma görseli 2:1, sade sohbet
- **Cuma Mesajı:** görsel yatay **2:1** (2000×1000) oldu. Yerleşim dikey orta eksene göre simetrik: iki üst köşede birbirinin aynası iki hilal, aynalanmış yıldızlar, ortalı desen ve cami silueti, eşit kenar boşluklu ortalı hadis paneli. Hadis satırları tüm genişliğe yayılmaz; yazı boyutu metnin uzunluğuna göre sığacak en büyük boyuta ayarlanır.
- **Sohbet:** “Hızlı başla” düğmeleri kaldırıldı; boş ekranda yalnızca kısa bir ipucu kalır. İsteğe artık sabit bir yönerge eklenmez (önceki mesajlar yine gönderilir) ve yanıt olduğu gibi gösterilir (biçim düzeltmesi yok).

### Değişti (1.002) — Sayfa kenarı algılama
- Sayfa çerçevesi daha doğru yere oturur: açık renkli masada beyaz sayfa ve içinde yoğun tablo/metin olan sayfalar artık bulunuyor (yoğun metin kenar eşiğini sayfa kenarının üstüne çıkarmıyor; sayfadaki tablo çizgileri çerçeveyi içeri çekmiyor).
- Kenar algılama rengi de kullanır (renkli masa / kâğıt farkı); kameradaki canlı algılama dahil.
- Kenar çizgilerine ek olarak “parlak, renksiz bölge” adayı: iki aday da denenir, kenarlarca daha iyi desteklenen seçilir. Galeriden gelen zaten kırpılmış görüntüler eskisi gibi tümüyle alınır.
- Çekilen ve içe aktarılan sayfalarda köşeler daha yüksek çözünürlükte inceltilir (canlı önizlemede yapılmaz).
- Canlı çerçeve titremez: son karelerin ortancası gösterilir, birkaç kare sabit kalınca çıkar, tek tük kaçan karede kaybolmaz, sayfa değişince sıfırlanır.

### Değişti (1.001)
- **Cuma Mesajı:** görselin en altındaki ince siyah şerit (zemin) kaldırıldı; görsel altta doğrudan arka plan rengiyle biter.
- **Belgeler → Sayfalar:** liste 3 sütunlu, daha sık bir ızgara oldu (küçük sayfa önizlemesi, altında sayfa numarası ve filtre).
- Sıralama yukarı/aşağı düğmeleri yerine **basılı tutup sürükle-bırak** ile yapılır; liste kenarına yaklaşınca kendiliğinden kayar. Her sayfada küçük **Döndür**, **Kırp** ve **Sil** (iki dokunuş) düğmeleri kaldı.
- Üstte tek bir **“Filtre (tümü)”** düğmesi: dokununca filtreler açılır, seçilen filtre tüm sayfalara uygulanır (sonraki sayfalar için de varsayılan olur); önizlemeler arka planda tek tek yenilenir. Tek sayfanın filtresi için sayfaya dokun (filtre ekranı açılır).
- Alttaki dört düğme (**Sayfa ekle**, **Metne çevir**, **Tıbbi rapor**, **Kaydet**) daha küçük, simge + kısa etiketle tek satırda.

## 1.014 – 1.033
### Değişti (1.033) — Kararlılık ve temizlik
- Galeriden ya da paylaşımla tek seferde en çok **50 görüntü** alınır; fazlası eklenmez ve bunu bildiren bir not çıkar (çok sayıda görüntüde bellek ve bekleme sorununu önler).
- Metne çevir / Tıbbi rapor: bir sayfa okunurken hata olursa o sayfanın görüntüsü bellekte kalmıyor.
- Önceki akışlardan kalan önbellek dosyaları artık arka planda silinir (Belgeler açılırken takılma yok).
- Kullanılmayan kod kaldırıldı, yinelenen dosya silme yardımcıları teke indirildi. Görünür davranış değişmedi.
### Değişti (1.032)
- **Belgeler** artık tek bir belge akışı: kart doğrudan kaynak seçimini açar — **Kamera**, **Galeri** (sistem Fotoğraf Seçicisi, kamera açılmaz) ve **Wi-Fi tarayıcı**. Hepsi aynı sayfa listesine gider; kaynaklar karıştırılabilir (“Sayfa ekle” ya da geri ile Belgeler ekranına dönüp başka kaynaktan ekle; sayfalar kaybolmaz, altta “Sayfalar (n)”). Ayrı Belge Tarayıcı, Ağ Tarayıcı ve OCR girişleri kalktı.
- Sayfa listesinin altında üç çıktı: **Kaydet** (PDF/JPEG, isteğe bağlı aranabilir PDF; eskisi gibi), **Metne çevir** (cihazda OCR, seçili dillerle; sonuç ekranında dil değiştirip yeniden okuma, isteğe bağlı cilalama) ve **Tıbbi rapor** (önceki tıbbi OCR: Almanca, cihazda maskeleme, sayfa sıralama ve temizleme). OCR artık sayfaların kırpılmış, döndürülmüş ve filtrelenmiş hâlini okur; sonuçtan geri sayfalara dönülür, düzeltip yeniden okunabilir. Akış Belgeler ekranından çıkınca (ya da Kaydet → “Bitti”) biter, sayfalar silinir.
- Paylaşım menüsünde yeni **“Metne çevir”**: başka bir uygulamadan paylaşılan bir ya da birden çok fotoğraf hemen kopyalanıp kırpılır ve doğrudan metne çevrilir (gerekirse önce dil verisi). PDF paylaşımı alınmaz. “YouTube Özet” metin paylaşımı eskisi gibi.
- OCR artık galeri izni istemez (eski OCR'ın fotoğraf ızgarası kaldırıldı); `READ_MEDIA_IMAGES` yalnızca Fotoğraf Sıkıştır için kalır. Çok büyük (64 MB üstü) içe aktarılan dosyalar okunamaz olarak işaretlenir.
### Değişti (1.031)
- **Ana sayfa** dört karta toplandı (2 × 2): **Belgeler** (Belge Tarayıcı, Ağ Tarayıcı, OCR), **Dini** (Namaz Vakitleri, Kıble, Cuma, Helal Sorgu), **Araçlar** (QR, Fotoğraf Sıkıştır, YouTube Özeti, Uygulamalar) ve **Sohbet**. Grup kartı o gruptaki araçların listesini açar; araçtan geri grup listesine, oradan ana sayfaya dönülür. Sohbet doğrudan açılır.
- Dini kartında konum kayıtlıysa sonraki vakit görünür (ör. “Sonraki: İkindi 14:32”). Ayarlar düğmesi, güncelleme bandı, QR hızlı ayar kutucuğu ve YouTube'a metin paylaşımı eskisi gibi.
### Değişti (1.030)
- **Belge Tarayıcı:** deklanşör sesi kaldırıldı; çekimdeki beyaz parlama yerine kısa ve hafif bir karartma + kartın bir an küçülmesi, titreşim ve “Bitti (n)” düğmesinde küçük bir sıçrama.
- Galeriden ekleme artık sistem **Fotoğraf Seçicisi**ni kullanır (Android 13+ ya da güncellemesi gelmiş Android 11/12; yoksa önceki dosya seçici). Seçici açıkken kamera kapalıdır, vazgeçince yeniden açılır.
- Galeriden gelen, **zaten kırpılmış** görüntüler artık içteki bir tablo, kutu, paragraf ya da fotoğraf yüzünden yanlış kırpılmıyor: kenarları kâğıt gibi görünen görüntü olduğu gibi alınır; masa üstünde çekilmiş sayfalarda kenar yalnızca güvenilir ve makul büyüklükteyse kullanılır, değilse tüm görüntü alınır (Kırp → “Algıla” / “Tümü” ile her zaman değiştirilebilir). Açık renkli masadaki sayfalar da artık bulunuyor. Yapay test sayfalarında: kırpılmış görüntülerin 450/450'si doğru (önce 154/450); koyu/gri/ahşap zeminde sayfa bulma kamera algılamasıyla aynı (68/90), açık zeminde 40/60 (önce 0/60). Kameranın canlı algılaması değişmedi.
- **PDF** sayfaları A4 300 dpi'ye göre boyutlanır (uzun kenar en çok 3508 px, büyütme yok), JPEG kalitesi 85 → 90: dosyalar daha küçük ve baskıda yeterince keskin. JPEG kaydı değişmedi.
- Sayfa listesinde her sayfaya **Döndür** (90°) düğmesi; düğmeler kartın altında tam genişlikte.
- **Ağ Tarayıcı:** kayıtlı ayarı olmayan tarayıcıda varsayılan çözünürlük 300 dpi (destekleniyorsa).
### Eklendi (1.029)
- **Belge Tarayıcı** aracı: kamerayla çok sayfalı tarama; sayfa kenarı canlı algılanır ve önizlemede çizilir, isteğe bağlı **otomatik çekim** (çerçeve ~1 sn sabit kalınca), fener, sayfa şeridi. Galeriden çoklu seçimle içe aktarma (görüntüler de otomatik kırpılır). Kırpma ekranında 4 sürüklenebilir köşe ve büyüteç, “Tümü”, “Algıla”, “Döndür”. Sayfa listesinde sıralama, silme, yeniden kırpma ve filtre: Orijinal, Otomatik, Gri, Siyah-Beyaz, Gölge giderme (bir sayfaya ya da tümüne). Kayıt: **PDF** (`Documents/Kolay`) ya da sayfa başına **JPEG** (`Pictures/Kolay`); isteğe bağlı OCR ile **aranabilir PDF** (görünmez metin katmanı) ve metni kopyala / paylaş. Varsayılan dosya adı `Tarama_yyyyMMdd_HHmm`. Her şey cihazda; sayfa görüntüleri yalnızca tarama sürerken uygulamanın önbelleğinde durur.
- **Ağ Tarayıcı** aracı: Wi-Fi'daki eSCL / AirScan (Mopria) tarayıcılar ağda kendiliğinden bulunur (mDNS) ya da IP/adres elle girilir (son adresler hatırlanır). Camdan ya da besleyiciden (çift taraflı dahil, tarayıcı sunuyorsa) tarama; çözünürlük (150/200/300 dpi, tarayıcının desteklediklerinden), renk (Renkli / Gri / Siyah-beyaz), kâğıt (A4 / Letter); ayarlar tarayıcı başına hatırlanır. Camda “Bir sayfa daha tara” ile çok sayfa; tarama sırasında “Vazgeç” işi tarayıcıda da iptal eder. Sayfalar Belge Tarayıcı'nın sayfa listesine gelir: sıralama, kırpma, filtre, PDF/JPEG ve isteğe bağlı OCR aynı. Yalnızca PDF veren tarayıcıların sayfaları cihazda görüntüye çevrilir. Yalnızca WSD destekleyen tarayıcılar desteklenmez.
- Ağ Tarayıcı güvenliği: yalnızca yerel ağ adreslerine bağlanır; önce HTTPS, tarayıcı sertifikası ilk bağlantıda sabitlenir (parmak izi gösterilir), sonradan değişirse bağlanmaz ve uyarır (“Güveni sıfırla” ile kaldırılabilir). HTTPS sunmayan tarayıcıya yalnızca yerel ağda şifresiz bağlanılır; sertifikası sabitlenmiş tarayıcı şifresize düşürülmez.
- **OCR dilleri** ekranı: Almanca, Türkçe ve İngilizce dil verisi (tessdata_fast, sabit sürüm) ilk kullanımda indirilir; boyut ve SHA-256 doğrulanır, dil başına boyut görünür, silinebilir.
- OCR aracının *Genel* modunda dil seçimi (birden çok dil birlikte, ör. Almanca + Türkçe; son seçim hatırlanır). Helal Sorgu etiket okuması Türkçe veri yüklüyse Almanca + Türkçe okur.
- Yeni izin yok (galeri içe aktarma sistem seçicisiyle; ağda tarayıcı bulma ek izin istemez).
### Değişti (1.029)
- Almanca OCR verisi artık APK'da değil, gerektiğinde indiriliyor: APK yaklaşık **0,77 MB küçüldü** (yerel derleme: 4,82 → 4,05 MB; yeni araçlarla birlikte 4,09 MB). Önceki sürümlerin telefona kopyaladığı Almanca veri korunur ve kullanılmaya devam eder; yeni kurulumda OCR ilk kullanımda indirme önerir.
### Değişti (1.025)
- **OCR (Tıbbi mod):** internet yoksa, anahtar girilmemişse veya cilalama başarısız olursa sonuç artık hiçbir not eklenmeden doğrudan yerel (maskelenmiş) OCR metni olarak gelir; sonuç ekranındaki **Cilala** düğmesiyle metin sonradan gönderilip sıralanıp düzeltilebilir (“Yerel metni göster” ile geri dönülür). Başarılı durumda davranış aynı.
- OCR koduna ve ekranlarına hizmet adı girmez; ortak bulut istemcisi `Llm` olarak yeniden adlandırıldı.
### Değişti (1.024)
- Namaz Vakitleri: sabah namazından sonra güneş doğana kadar “Sıradaki vakit” artık **Güneş** saatini gösterir (geri sayım ve listedeki vurgu dahil); widget da bu arada güneşin doğuş saatini köşede **g** harfiyle gösterir.
### Değişti (1.023)
- Uygulamanın renkleri (düğmeler, vurgular, ikon kutuları, arka plan ve kartlar) artık uygulama ikonuyla aynı kaynaktan, Android'in duvar kâğıdına göre ürettiği sistem renklerinden geliyor (Android 12+); duvar kâğıdı değişince uygulama da değişir. Ana sayfa ve Ayarlar'daki ikon kutuları vurgu renginin birbirine yakın üç tonu arasında sırayla değişir. Kırmızı/yeşil/sarı uyarı renkleri sabit kaldı; Android 10–11'de eski sabit renkler sürer.
### Değişti (1.022)
- Namaz vakti widget'ında sağ üst köşede, gösterilen saatin hangi vakte ait olduğunu belirten küçük harf: s (sabah), ö (öğle), i (ikindi), a (akşam), y (yatsı). Saatle aynı renk geçişinde.
### Değişti (1.021)
- **Cuma Mesajı** hadisleri daha temiz bir kaynaktan yenilendi: Diyanet'in *Hadislerle İslâm* eserinden, bugünkü Türkçeyle, yalnızca Peygamber'in sözü (ravi zinciri, olay anlatımı ve köşeli açıklama kalabalığı yok), öğüt içeren **274** hadis.
### Değişti (1.020)
- **Cuma Mesajı** hadisleri ayıklandı: 1000 hadisten yalnızca Müslümana öğüt içeren **327** hadis kaldı. Kehanetler ve kıyamet alametleri, cennet-cehennem tasvirleri, sahabe menkıbeleri, siyer anlatıları, salt dua metinleri ve teknik fıkıh hükümleri (alım-satım, zekat oranları, namaz/oruç ayrıntıları) çıkarıldı; kalan birkaç tekrar da silindi.
### Değişti (1.019)
- **Sohbet** karosu (yeni): ufak tefek işler için sohbet kutusu — soru sor, metni düzelt, çevir, özetle, mesaj taslağı yaz. Çok turlu konuşur, yanıtlar seçilip kopyalanabilir, “Yeni sohbet” ile sıfırlanır. Ayarlar'daki anahtarı kullanır; konuşma yalnızca bellekte tutulur, diske/loga yazılmaz, ekrandan çıkınca silinir.
- **Cuma Mesajı** hadisleri yenilendi: 189 kendi meâlimiz yerine Prof. Dr. İbrahim Canan'ın Kütüb-i Sitte tercümesinden (muhaddis.org veritabanı) seçilmiş, tekrarsız **1000 hadis**; kaynak satırında kitap ve bab numarası (ör. “Buhârî, Edeb 27”). Hadisler APK içinde `assets/hadiths.tsv` dosyasında.
- Cilalama hata iletileri sadeleşti (kota doldu, anahtar kabul edilmedi, sunucu hatası ayrı ayrı).
### Kaldırıldı (1.019)
- **Tıbbi Hesap** aracı ve kodu tamamen kaldırıldı.
### Eklendi (1.018)
- **Kıble** aracı: Namaz Vakitleri'nde kaydedilen konumdan kıble açısı ve Kâbe'ye uzaklık; telefonun pusulası (dönme vektörü sensörü, yoksa ivmeölçer + manyetometre) ile dönen kadran, Kâbe işareti, “Sağa/Sola X° dön” yönlendirmesi; kıbleye ±3° içinde dönünce yeşile döner ve titreşir. Manyetik sapma otomatik düzeltilir; telefon dik tutulunca veya pusula ayarsızken uyarı çıkar. Yeni izin yok.
- **Tıbbi Hesap** aracı (çevrimdışı): eGFR (CKD-EPI 2021), kreatinin klirensi (Cockcroft–Gault), VKİ ve vücut yüzey alanı, QTc (Bazett; Fridericia/Framingham da), CHA₂DS₂-VA (ESC 2024; VASc da gösterilir), HAS-BLED, Wells (PE), CURB-65, qSOFA, Glasgow Koma Skalası, düzeltilmiş kalsiyum, anyon açığı. Kreatinin ve kalsiyumda birim seçimi (mg/dL · µmol/L / mmol/L); sonuç kartı altta sabit, her değişiklikte güncellenir. Girilen değerler hiçbir yere yazılmaz.
- **QR oluşturma** (QR aracında “QR oluştur”): metin/bağlantı, Wi-Fi (ağ adı, şifre, güvenlik, gizli ağ — okutan telefon doğrudan bağlanır) ve kişi kartı (vCard). Yazarken önizleme; koda dokununca ekran parlaklığı artar; PNG olarak Pictures/Kolay'a kaydet veya paylaş. Araç adı “QR Kod” oldu.
### Değişti (1.017)
- Logo: açılış animasyonu kaldırıldı; yerine boşta animasyon: O harfi 6 sn'de bir madeni para gibi dikey ekseni etrafında bir tur döner (parıltı ve nokta nefesi sürer). Ana sayfa başlığı baştan ince.
- Helal Sorgu: “Barkod” ve “İçindekiler” iki eşit mod (önceden içindekiler barkodun alt sayfasıydı); İçindekiler ekranında geri tuşu artık ana sayfaya döner. Başlıklar sadeleşti (ikisi de “Helal Sorgu”, altında modun kısa açıklaması), mod etiketi “Etiket (OCR)” → “İçindekiler”, alt notlar kısaldı. Sonuç ekranında geri ana sayfaya, “Yeni sorgu” aynı moda gider.
- Segmentli seçici (OCR ve Helal modları): ikon yazının hemen yanında; dar ekranda/büyük yazı tipinde yazı üst üste binmek yerine “…” ile kısalır.
### Değişti (1.016)
- Ana sayfa başlığı logonun giriş animasyonu bitince daralır (logo ve “Kolay” yazısı küçülür, “Araç kutun” katlanır); araçlar yukarı çıkar. “Yeni sürüm hazır” bandı da inceldi.
- APK küçültüldü: R8 kod küçültme + kullanılmayan kaynakların atılması, Tesseract kütüphaneleri ve OCR verisi APK içinde sıkıştırılmış (her güncellemede inen dosya ~10,7 MB'den yaklaşık yarısına iner; kütüphaneler kurulumda bir kez açılır). Kullanılmayan kod (eski hatırlatıcı açma/kapama, ikon, yardımcılar, import'lar) silindi.
### Değişti (1.015)
- Namaz: ikindi vakti Diyanet takvimindeki gibi **asr-ı evvel** (gölge = boy) ile hesaplanır; önceden Hanefi asr-ı sani (gölge = 2 boy) idi ve kışın ~40 dk geç çıkıyordu (örnek konum, 1 Kasım: 15:20 → 14:42). Widget ve hatırlatıcılar da buna göre kayar.
### Değişti (tek APK — 1.014)
- **Kabuk + modül düzeni kaldırıldı; Kolay artık tek APK.** Uygulama kendini GitHub'dan indirip doğrular ve kurar: ana sayfadaki “Yeni sürüm hazır” bandı veya Ayarlar → “Şimdi kur”. Android 12+'da genellikle onaysız; uygulama ekranda değilken arka planda kendiliğinden kurulur (Android onay isterse bildirim çıkar). İkon/izin/widget değişiklikleri artık ayrı “kabuk güncellemesi” istemez.
- Eski kurulumlar (kabuk ≤ 1.013) yeni APK'yı Ayarlar → “Kabuğu indir ve yükle” ile bir kez alır; anahtar, ayarlar, widget ve kısayollar korunur. Eski modül dosyaları ilk açılışta silinir.
- Kaldırılan: otomatik kara liste/geri dönüş (çöken sürüm önceki modüle düşmez; düzeltme daha yüksek sürümle gelir), `payload.apk`, `sdk` modülü.
- Uygulama Güncelle: liste tek kartta ince satırlar; takibi kapatılanlar alttaki “KAPALI” grubuna iner. Kaynak iki seçenek: **M+P** (APKMirror + APKPure, hangisinde daha yeni sürüm varsa ondan iner) ve **Lite** (LiteAPKs); satırdaki rozete dokununca değişir.

## 1.014 öncesi (özet)
Kabuk + modül düzeniyle yayınlanan 1.0.x sürümleri; ayrıntılı notlar git geçmişindedir. Bugünkü araçların çoğu o dönemde eklendi:
OCR (Tesseract, tıbbi mod + yerel isim maskeleme), Helal Sorgu, Cuma Mesajı, YouTube Özeti, Fotoğraf Sıkıştır, QR okuyucu, Namaz Vakitleri + widget + hatırlatıcılar,
Uygulama Güncelle; ayrıca açık/koyu tema, ortak arayüz ölçüleri, canlı “Ko” logosu, ECDSA imzalı kendi kendini güncelleme ve Gradle bağımlılık doğrulaması.
Kaldırılanlar: Sesli Not, Tıbbi Hesap, Cuma görseli yön seçeneği, ekran görüntüsü engeli, otomatik geri dönüş (kara liste) ve `payload.apk`/`sdk` modülü.
