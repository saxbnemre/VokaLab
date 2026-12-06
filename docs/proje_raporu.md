# VokaLab: Ev Stüdyosu Ekipmanları ve Müzik Araçları Android Mobil Uygulaması

**Kocaeli Üniversitesi Teknoloji Fakültesi — Bilişim Sistemleri Mühendisliği Bölümü**  
**2026-2027 Güz Dönemi | TBL223: Mobil Uygulama Geliştirme Dersi Proje Raporu**

- **Öğrenci Adı Soyadı:** Emre Geyikçioğlu  
- **Öğrenci Numarası:** 231307079  
- **GitHub Deposu:** https://github.com/saxbnemre/VokaLab  
- **Proje Dosyaları Paylaşım Bağlantısı (Google Drive):** https://drive.google.com/drive/folders/1ZyvEd6rYOvPe9Ivo45DidaibjPsQi4PO?usp=sharing

---

## 1. Özet

Ev stüdyosu kurmak ve vokal kaydı almak isteyen müzisyenler; donanım seçimi, fiyat karşılaştırması, tempo ölçümü ve referans parça incelemesi gibi ihtiyaçları için farklı platformlar arasında geçiş yapmak zorunda kalmaktadır. Bu çalışmada, Android Studio ve Kotlin kullanılarak geliştirilen **VokaLab** mobil uygulaması sunulmaktadır. Uygulama, vokal ve ev stüdyosu ekipmanlarına odaklanan rol tabanlı (`Admin` ve `User`) bir e-ticaret sistemini, kayıt sürecini destekleyen yerel ve çevrim içi müzik araçlarıyla tek arayüzde birleştirir.

Mimari olarak MVVM (Model-View-ViewModel), Repository deseni, Kotlin Coroutines, `StateFlow` ve Jetpack Compose (Material 3) tercih edilmiştir. Kimlik doğrulama ve gerçek zamanlı NoSQL veri yönetimi Firebase Authentication ile Cloud Firestore üzerinde kurgulanmış; stok tutarlılığı Firestore Transaction mekanizmasıyla garanti altına alınmıştır. Ayrıca uygulamada iki farklı üçüncü taraf Web API entegrasyonu bulunmaktadır: **Deezer Public API** ile albüm kapaklı referans parça arama, 30 saniyelik canlı ses önizleme, BPM ve mastering gain (dB) inceleme; **Frankfurter API** ile Türk Lirası bazlı canlı döviz kuru karşılaştırması yapılmaktadır. Toplam 15 ekran, 18 adet JUnit birim testi, R8/ProGuard optimizasyonlu Release AAB derlemesi ve JSON tabanlı Firestore yedekleme araçları eksiksiz biçimde doğrulanmıştır.

**Anahtar Kelimeler:** Android, Kotlin, Jetpack Compose, Cloud Firestore, MVVM, E-Ticaret, Web API, Tap BPM.

---

## 2. Giriş

Son yıllarda bağımsız müzik üretimi ve ev stüdyosu kültürünün yaygınlaşmasıyla birlikte kondenser mikrofonlar, USB-C ses kartları, kapalı arka referans kulaklıklar, pop filtreler ve mikrofon standları gibi donanımlara olan talep belirgin biçimde artmıştır. Bununla birlikte müzisyenler yalnızca ekipman satın almakla kalmamakta; kayıt öncesinde parçanın temposunu (BPM) belirlemek, referans aldıkları kayıtların ses karakterini ve ses seviyesini (gain) dinlemek ve çoğunlukla döviz kurundan etkilenen ekipman fiyatlarını karşılaştırmak istemektedir.

Bu projenin temel amacı, TBL223 Mobil Uygulama Geliştirme dersi kapsamındaki tüm işlevsel, teknik ve yazılım mühendisliği gereksinimlerini karşılayan, Google Play Store dağıtımına hazır bir Android uygulaması geliştirmektir. Proje kapsamında belirlenen başlıca hedefler şunlardır:

1. E-posta/şifre tabanlı güvenli kullanıcı kaydı, girişi, profil güncelleme, e-posta doğrulamalı şifre sıfırlama ve hesap pasifleştirme süreçlerinin uygulanması.
2. `Admin` ve `User` rollerinin hem arayüz akışı hem de sunucu tarafı veritabanı güvenlik kurallarıyla ayrıştırılması.
3. Ürün CRUD operasyonlarının, ürün fotoğrafı ekleme/güncelleme/silme işlemlerinin, stok kontrollü satış yönetiminin, kullanıcı yönetiminin ve sipariş onay akışının eksiksiz gerçekleştirilmesi.
4. En az yedi ekran koşulunun ötesine geçilerek, 15 işlevsel ekran ve iki farklı harici Web API entegrasyonunun kararlı biçimde sunulması.
5. En az 10'ar ürün ve kullanıcı kaydıyla Cloud Firestore veritabanının doldurulması, JSON yedekleme/geri yükleme mekanizmasının oluşturulması ve birim testlerle iş kurallarının doğrulanması.

---

## 3. Yöntem

### 3.1. Sistem Mimarisi ve Kullanılan Teknolojiler

Uygulama, sürdürülebilirlik ve test edilebilirlik ilkeleri doğrultusunda üç ana katmana ayrılmıştır: **Sunum Katmanı (UI)**, **Durum Yönetimi Katmanı (ViewModel)** ve **Veri Katmanı (Repository & Remote API)**. Bağımlılık yönetimi derleme süresini hızlandırmak ve kod okunabilirliğini artırmak amacıyla `VokaLabApplication` içerisinde başlatılan `AppContainer` sınıfıyla (Manuel Dependency Injection) sağlanmıştır.

| Bileşen | Kullanılan Teknoloji | Sürüm / Yapılandırma |
|---|---|---|
| Geliştirme Ortamı & Dil | Android Studio, Kotlin | Kotlin 2.1.21, JVM 17 |
| Derleme & SDK | Gradle Kotlin DSL, AGP | Gradle 8.13, AGP 8.10.1, `minSdk=24`, `targetSdk=35` |
| Arayüz & Navigasyon | Jetpack Compose (Material 3) | Compose BOM `2025.05.00`, Navigation `2.8.9` |
| Asenkron Programlama | Kotlin Coroutines & Flow | `kotlinx-coroutines-android 1.10.1` |
| Kimlik & Veritabanı | Firebase Auth & Cloud Firestore | Firebase BoM `33.15.0` |
| Harici Web API İstemcisi | Retrofit 2, OkHttp 4, Gson | Retrofit `2.11.0`, OkHttp `4.12.0` |
| Görsel & Medya | Coil Compose, Android `MediaPlayer` | Coil `2.7.0`, 30 sn MP3 akışı |

Arayüz tasarımında okunabilirliği yüksek, krem zemin (`#F3EEE2` / `#FAF7F0`) ve mürekkep siyahı (`#0E0E0C`) vurgulara dayanan monokrom bir stüdyo dili benimsenmiştir. Tüm sayısal değerler (TL fiyatları, döviz kurları, BPM, aralık süresi ve sipariş numaraları) görsel hizalama için eş aralıklı (monospace) yazı tipiyle gösterilmektedir.

### 3.2. Veritabanı Tasarımı ve Varlık-İlişki Diyagramı (ERD)

Veri depolama katmanında Google Cloud Firestore NoSQL belge veritabanı kullanılmıştır. Veritabanı dört ana yapıdan oluşur: `users`, `products`, `orders` kök koleksiyonları ile her kullanıcı belgesinin altında yer alan `users/{uid}/cartItems` alt koleksiyonu.

```mermaid
erDiagram
    USERS {
        string uid PK
        string firstName
        string lastName
        string email
        string role "USER | ADMIN"
        boolean isActive
        long createdAt
        long updatedAt
    }

    PRODUCTS {
        string id PK
        string name
        string description
        string category
        double priceTry
        int stock
        boolean isOnSale
        list images "URL veya Base64 JPEG"
        long createdAt
        long updatedAt
    }

    CART_ITEMS {
        string productId PK
        string productName
        string productImage
        double unitPriceTry
        int quantity
        long addedAt
    }

    ORDERS {
        string id PK
        string userId FK
        string userFullName
        string userEmail
        string shippingAddress
        string note
        double totalTry
        string status "PENDING | APPROVED | REJECTED"
        list items "OrderItem[]"
        long createdAt
        long updatedAt
    }

    USERS ||--o{ CART_ITEMS : "alt koleksiyon (cartItems)"
    PRODUCTS ||--o{ CART_ITEMS : "referans"
    USERS ||--o{ ORDERS : "sipariş oluşturur"
    PRODUCTS ||--o{ ORDERS : "sipariş kalemleri"
```

Ücretsiz Spark planı kısıtları göz önüne alınarak, yöneticinin cihaz galerisinden eklediği veya güncellediği ürün fotoğrafları `ImageCompressionUtil` sınıfı tarafından en fazla 640 px boyutunda ve %75 JPEG kalitesinde sıkıştırılarak (~40–70 KB) `data:image/jpeg;base64,...` biçiminde ürün dokümanının `images` dizisinde saklanmaktadır. Böylece harici ücretli depolama gereksinimi olmadan çoklu fotoğraf ekleme, değiştirme ve silme işlemleri tam işlevsel çalışmaktadır.

### 3.3. Rol Tabanlı Erişim Kontrolü ve Güvenlik Kuralları

Kullanıcı giriş yaptığında `AuthRepository.observeSession()` akışı hem Firebase Auth durumunu hem de `users/{uid}` Firestore belgesini `SnapshotListener` ile canlı dinler. Hesabı pasifleştirilen (`isActive == false`) veya yönetici tarafından silinen bir kullanıcının oturumu anında sonlandırılır. Aynı zamanda `firebase/firestore.rules` dosyasında sunucu tarafı yetkilendirme kuralları tanımlanmıştır:
- Yeni kayıt olan kullanıcı yalnızca `role == "USER"` ve `isActive == true` değerleriyle kendi belgesini oluşturabilir.
- Ürün ekleme, silme, fiyat değiştirme, kullanıcı dondurma/silme ve sipariş onaylama işlemleri yalnızca `isAdmin()` doğrulamasından geçen yöneticilere açıktır.
- Standart kullanıcılar sipariş verirken yalnızca kendi `orders` belgesini `PENDING` durumunda oluşturabilir ve ürün stoğunu azaltabilir.

### 3.4. Kritik İş Akışları ve Sözde Kod (Pseudocode)

#### A. Atomik Sipariş Oluşturma ve Stok Güncelleme Akışı

Eş zamanlı alışveriş senaryolarında stok tutarsızlığını önlemek amacıyla sipariş oluşturma işlemi tek bir Cloud Firestore Transaction bloğu içinde yürütülür:

```mermaid
flowchart TD
    A["Kullanıcı 'Sipariş Ver' butonuna basar"] --> B{"Sepet dolu ve\nadres >= 5 karakter mi?"}
    B -- Hayır --> C["Doğrulama hatası göster"]
    B -- Evet --> D["Firestore Transaction Başlat"]
    D --> E["Sepetteki her ürünün güncel\nFirestore belgesini oku"]
    E --> F{"Ürün satışta ve\nstok >= adet mi?"}
    F -- Hayır --> G["Transaction İptal Et\n(Yetersiz stok uyarısı)"]
    F -- Evet --> H["Yeni stok = stok - adet\nStok == 0 ise isOnSale = false"]
    H --> I["Güncel fiyatlarla totalTry hesapla\norders belgesini PENDING kaydet"]
    I --> J["Kullanıcının cartItems\nbelgelerini sil"]
    J --> K["Transaction Commit\nSiparişlerim ekranına yönlendir"]
```

```text
ALGORİTMA SiparisOlustur(kullanici, sepetKalemleri, adres, not):
    EĞER sepetKalemleri BOŞ İSE HATA("Sepet boş")
    EĞER uzunluk(adres) < 5 İSE HATA("Geçerli teslimat adresi girin")

    FIRESTORE_TRANSACTION BAŞLAT:
        dogrulanmisKalemler <- []
        guncellemeler <- []
        HER kalem İÇİN sepetKalemleri:
            urun <- OKU("products/" + kalem.productId)
            EĞER urun YOK VEYA urun.isOnSale == FALSE İSE İPTAL_ET("Ürün satış dışı")
            EĞER urun.stock < kalem.quantity İSE İPTAL_ET("Yetersiz stok")
            kalanStok <- urun.stock - kalem.quantity
            guncellemeler.EKLE(urun.id, kalanStok, kalanStok > 0)
            dogrulanmisKalemler.EKLE(urun.id, urun.name, urun.priceTry, kalem.quantity)

        toplamTutar <- TOPLA(kalem.unitPriceTry * kalem.quantity)
        HER (urunId, yeniStok, satisDurumu) İÇİN guncellemeler:
            GÜNCELLE("products/" + urunId, stock=yeniStok, isOnSale=satisDurumu)

        KAYDET("orders/" + yeniId, userId=kullanici.uid, totalTry=toplamTutar,
               status="PENDING", items=dogrulanmisKalemler, shippingAddress=adres)
        SİL("users/" + kullanici.uid + "/cartItems/*")
    TRANSACTION BİTİR
```

Yönetici bekleyen bir siparişi reddettiğinde (`rejectOrder`), yine atomik bir Transaction ile sipariş durumu `REJECTED` yapılır ve ilgili ürünlerin stokları veritabanına geri iade edilir.

#### B. Tap BPM Tempo Hesaplama Algoritması

Tap BPM aracı (`BpmCalculator`), ritme göre yapılan dokunuş zaman damgalarından (ms) kararlı tempo üretmek üzere kayan pencere (son 8 aralık) ve medyan tabanlı aykırı değer (outlier) filtresi kullanır:

```text
ALGORİTMA BpmHesapla(yeniZamanMs):
    EĞER zamanDamgalari BOŞ DEĞİL İSE:
        fark <- yeniZamanMs - zamanDamgalari.SON
        EĞER fark > 2500 ms İSE zamanDamgalari.TEMİZLE()
    zamanDamgalari.EKLE(yeniZamanMs)
    EĞER zamanDamgalari.BOYUT > 9 İSE zamanDamgalari.İLKİ_SİL()
    EĞER zamanDamgalari.BOYUT < 2 İSE DÖN (bpm = 0)

    araliklar <- ardışık zamanDamgalari farkları
    EĞER araliklar.BOYUT >= 4 İSE:
        medyan <- MEDYAN(araliklar)
        filtreli <- [x İÇİN araliklar | |x - medyan| <= medyan * 0.35]
    DEĞİLSE:
        filtreli <- araliklar

    ortalamaMs <- ORTALAMA(filtreli)
    bpm <- SINIRLA(YUVARLA(60000.0 / ortalamaMs), 30, 300)
    DÖN (bpm, ortalamaMs, TempoSinifi(bpm))
```

### 3.5. Harici Web API Entegrasyonları

1. **Deezer Public API (`Referans Parça & BPM` Ekranı):** Retrofit 2 aracılığıyla `GET https://api.deezer.com/search?q={sorgu}` uç noktasından parça listesi, albüm kapakları ve 30 saniyelik MP3 önizleme bağlantıları alınır. Seçilen parça için `GET https://api.deezer.com/track/{id}` çağrısıyla parçanın kayıtlı **BPM** ve **Mastering Gain (dB)** değerleri getirilir; ses önizlemesi Android `MediaPlayer` ile canlı olarak çalınır ve ekrandan ayrılırken kaynaklar güvenli biçimde serbest bırakılır.
2. **Frankfurter API (`Kur Karşılaştırma` Ekranı):** `GET https://api.frankfurter.dev/v1/latest?base=TRY&symbols=USD,EUR,GBP,CHF,JPY` uç noktasından Avrupa Merkez Bankası referans döviz kurları çekilir. Sonuçlar 10 dakika bellek içi önbellekte tutulur; hem serbest TL tutarı hem de mağazadaki aktif ürünlerin seçili para birimindeki karşılıkları anlık hesaplanır.

---

## 4. Deneysel Sonuçlar

### 4.1. Uygulama Ekran Kapsamı ve İşlevsel Doğrulama

Uygulamada toplam **15 ayrı ekran/rota** tasarlanıp uygulanmıştır: `Splash`, `Login`, `Register`, `Catalog` (Mağaza), `ProductDetail`, `Cart`, `UserOrders`, `ToolsHub`, `TapBpm`, `ReferenceTrack` (Deezer API), `CurrencyCompare` (Frankfurter API), `Profile`, `AdminProductList`, `AdminProductForm`, `AdminUserList` ve `AdminOrderList`.

Android emülatörü üzerinde canlı Firebase (`vokalab-b24cf`) bağlantısıyla gerçekleştirilen uçtan uca testlerde aşağıdaki senaryolar başarıyla doğrulanmıştır:
- Yeni kullanıcı kaydı, giriş, ad-soyad güncelleme, e-posta değiştirme bağlantısı, şifre güncelleme, şifre sıfırlama e-postası ve üyeliği pasifleştirdikten sonra tekrar girişin engellenmesi.
- Admin panelinden 12 örnek ekipman ve 10 örnek kullanıcı kaydının yüklenmesi, yeni ürün ekleme, galeriden fotoğraf ekleme/değiştirme/silme, stok `0` iken satışa sunma engelinin çalışması, kullanıcı dondurma/düzenleme/silme ve sipariş onaylama/reddetme.
- Standart kullanıcı hesabıyla sepete ürün ekleme, stok sınırına kadar adet değiştirme, atomik sipariş oluşturma ve sipariş sonrasında ürün stoğunun Firestore üzerinde eş zamanlı düşmesi.

*(Not: PDF tesliminden önce emülatörden alınan ekran görüntüleri — Giriş, Mağaza, Ürün Detay, Sepet, Tap BPM, Referans Parça & BPM, Kur Karşılaştırma ve Admin Panelleri — bu bölüme eklenecektir.)*

### 4.2. Otomatik Birim Testleri ve Derleme Sonuçları

Uygulamanın temel iş mantığı, algoritma doğruluğu ve API JSON ayrıştırma katmanı dört JUnit 4 test sınıfında yer alan **18 birim testi** ile doğrulanmıştır:

| Test Sınıfı | Kapsam | Test Sayısı | Sonuç |
|---|---|---|---|
| `BpmCalculatorTest` | 60/120 BPM hesabı, 2,5 sn sıfırlama, aykırı değer filtresi, 30–300 sınırlandırma | 6 | Başarılı |
| `StockAndCartRulesTest` | Stok 0 satış engeli, Firestore haritalama, sepet/sipariş toplamları, süre formatı | 6 | Başarılı |
| `ApiResponseParsingTest` | Deezer `/search` ve `/track/{id}` (BPM/Gain) ile Frankfurter TRY kur JSON ayrıştırma | 3 | Başarılı |
| `AdminRulesTest` | En az 10 ürün/kullanıcı veri kuralı, rol/aktiflik dönüşümü, kategori kapsamı | 3 | Başarılı |

Canlı Web API doğrulamalarında `api.frankfurter.dev/v1/latest?base=TRY` ve `api.deezer.com/search` + `/track/{id}` servislerinin tamamı HTTP 200 ile tutarlı JSON yanıtları döndürmüştür. Derleme doğrulamasında hem debug paketi (`.\gradlew.bat assembleDebug`) hem de Google Play Store dağıtımına yönelik R8 kod küçültme ve kaynak sıkıştırma etkinleştirilmiş release paketi (`.\gradlew.bat bundleRelease`) **sıfır hata ve sıfır derleyici uyarısı** ile üretilmiştir.

---

## 5. Sonuç ve Kazanımlar

VokaLab projesi ile mobil uygulama geliştirme yaşam döngüsünün gereksinim analizi, veri modelleme, arayüz tasarımı, bulut veritabanı entegrasyonu, üçüncü taraf Web API kullanımı, test ve dağıtım hazırlığı aşamalarının tamamı uçtan uca uygulanmıştır.

Geliştirme sürecinde elde edilen başlıca teknik kazanımlar şunlardır:
- Jetpack Compose ve `StateFlow` kullanarak reaktif ve durum tutarlılığı yüksek arayüzler inşa etme.
- Cloud Firestore üzerinde gerçek zamanlı dinleyiciler (`SnapshotListener`), atomik Transaction blokları ve rol tabanlı sunucu güvenlik kuralları (`firestore.rules`) tasarlama.
- Retrofit ve OkHttp ile farklı harici Web API servislerini tek katmanlı repository yapısında soyutlama ve ağ hatalarını kullanıcı dostu biçimde yönetme.
- ProGuard/R8 kuralları ile Google Play Store'a hazır `.aab` derlemesi alma ve Node.js `firebase-admin` tabanlı JSON veritabanı yedekleme/geri yükleme hattı kurma.

İlerleyen sürümlerde uygulamaya sanal ödeme altyapısı (iyzico/Stripe sandbox), kullanıcı ürün değerlendirmeleri, push bildirimleri (FCM ile sipariş onay bildirimi) ve çevrim dışı katalog önbelleği eklenerek kapsam daha da genişletilebilir.

---

## 6. Kaynakça

1. Android Developers. *Jetpack Compose Documentation & Material 3 Design Guidelines*. https://developer.android.com/compose
2. Android Developers. *Guide to App Architecture (MVVM & Repository Pattern)*. https://developer.android.com/topic/architecture
3. Kotlin Documentation. *Coroutines and StateFlow Guide*. https://kotlinlang.org/docs/coroutines-overview.html
4. Firebase Documentation. *Firebase Authentication & Cloud Firestore for Android*. https://firebase.google.com/docs/firestore
5. Firebase Documentation. *Cloud Firestore Security Rules Reference*. https://firebase.google.com/docs/firestore/security/get-started
6. Square Open Source. *Retrofit — Type-safe HTTP Client for Android and Java*. https://square.github.io/retrofit/
7. Deezer Developers. *Deezer Simple Public API Documentation*. https://developers.deezer.com/api
8. Frankfurter API. *Free Foreign Exchange Rates API Documentation*. https://frankfurter.dev/
9. Coil Contributors. *Coil — Image Loading for Android and Compose*. https://coil-kt.github.io/coil/
