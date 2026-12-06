# VokaLab — Ev Stüdyosu Ekipmanları ve Müzik Araçları Mobil Uygulaması

**Kocaeli Üniversitesi Teknoloji Fakültesi — Bilişim Sistemleri Mühendisliği**  
**2026-2027 Güz Dönemi | TBL223: Mobil Uygulama Geliştirme Projesi**

VokaLab, vokal kaydı ve ev stüdyosu kurulumu ile ilgilenen müzisyenler için geliştirilmiş, Kotlin ve Jetpack Compose tabanlı bir Android mobil uygulamasıdır. Rol tabanlı (Admin / User) ekipman mağazasını; dokunmatik **Tap BPM** tempo ölçer, **Deezer Public API** destekli **Referans Parça & BPM** oynatıcısı ve **Frankfurter API** destekli **Kur Karşılaştırma** aracıyla tek çatı altında sunar.

---

## Temel Özellikler

### 1. Kullanıcı ve Rol Tabanlı Erişim (RBAC)
- **Kayıt ve Giriş:** E-posta, ad-soyad ve şifre ile Firebase Authentication üzerinden kayıt ve oturum açma.
- **Profil Yönetimi:** Ad-soyad güncelleme, yeniden doğrulamalı e-posta değiştirme (`verifyBeforeUpdateEmail`), mevcut şifre ile şifre güncelleme ve e-posta bağlantısıyla güvenli şifre sıfırlama (`sendPasswordResetEmail`).
- **Üyelik Pasifleştirme:** Standart kullanıcıların hesaplarını geçici olarak devre dışı bırakabilmesi (`isActive = false` + anlık oturum sonlandırma).
- **Rol Ayrımı (`USER` / `ADMIN`):** Hem istemci tarafı navigasyon hem de sunucu tarafı `firebase/firestore.rules` kuralları ile korunur. Admin hesapları ayrıca oturumu kapatmadan tek dokunuşla kullanıcı mağaza görünümünü önizleyebilir.

### 2. Standart Kullanıcı (User) Akışları
- **Mağaza Kataloğu:** 6 ekipman kategorisinde (Mikrofon, Ses Kartı, Kulaklık, Pop Filtre, Mikrofon Standı, Kablo ve Aksesuar) canlı arama ve filtreleme.
- **Ürün Detayı:** Çoklu fotoğraf galerisi, stok kontrolü, teknik açıklama ve adet seçimi.
- **Sepet ve Atomik Sipariş:** Stok sınırına bağlı adet artırma/azaltma, ürün çıkarma, TL genel toplamı ve **Cloud Firestore Transaction** ile stok düşümü + sipariş kaydı + sepet temizleme.
- **Sipariş Takibi:** Kullanıcının geçmiş siparişleri ve canlı onay durumları (*Onay Bekliyor / Onaylandı / Reddedildi*).

### 3. Yönetici (Admin) Akışları
- **Ürün ve Fotoğraf Yönetimi:** Yeni ürün ekleme, güncelleme, silme; galeriden (`PickVisualMedia`) sıkıştırılmış fotoğraf ekleme, değiştirme ve silme; **stok kontrolü ile** satışa sunma veya satıştan kaldırma (`stock == 0` iken satışa açma engellenir).
- **Kullanıcı Yönetimi:** Tüm kullanıcıları görüntüleme, ad/soyad/e-posta/rol güncelleme, hesap dondurma (pasifleştirme), yeniden aktifleştirme ve hesap silme.
- **Sipariş Yönetimi:** Tüm siparişleri durum filtresiyle görüntüleme, onaylama (`APPROVED`) ve stok iadeli reddetme (`REJECTED`).
- **Demo Veri Doldurma:** Yönetici ekranlarından tek dokunuşla 12 örnek stüdyo ekipmanı ve 10 örnek kullanıcı kaydı yüklenebilir.

### 4. Müzik Araçları ve Harici Web API Entegrasyonları
- **Tap BPM (Yerel Araç):** Son 8 dokunuşun medyan tabanlı aykırı değer temizlemesiyle anlık BPM, vuruş aralığı (ms), 4/4 ölçü süresi ve müzikal tempo sınıfı (*Largo–Presto*) hesabı.
- **Referans Parça & BPM (Web API #1 — Deezer Public API):** `https://api.deezer.com/search` ve `/track/{id}` uç noktalarıyla albüm kapaklı parça arama, `MediaPlayer` üzerinden 30 saniyelik canlı ses önizleme, parça BPM ve mastering gain (dB) görüntüleme.
- **Kur Karşılaştırma (Web API #2 — Frankfurter API):** `https://api.frankfurter.dev/v1/latest?base=TRY` uç noktasıyla güncel döviz kurları (USD, EUR, GBP, CHF, JPY), serbest TL çevirici ve mağaza ürünlerinin döviz karşılıkları (siparişlerin esas para birimi her zaman TL'dir).

---

## Teknoloji Yığını

| Katman | Teknoloji |
|---|---|
| Dil & Platform | Kotlin 2.1.21, Android SDK (`minSdk = 24`, `targetSdk = 35`, `compileSdk = 35`) |
| Arayüz | Jetpack Compose (Material 3, BOM `2025.05.00`), Navigation Compose |
| Mimari | MVVM, Repository Katmanı, `StateFlow`, Manuel Bağımlılık Yönetimi (`AppContainer`) |
| Kimlik Doğrulama & Veritabanı | Firebase Authentication, Cloud Firestore (Firebase BoM `33.15.0`) |
| Ağ & Medya | Retrofit 2, OkHttp 4, Gson, Coil Compose, Android `MediaPlayer` |
| Derleme & Dağıtım | Gradle 8.13 (Kotlin DSL), AGP 8.10.1, R8/ProGuard Release AAB |

---

## Klasör Yapısı

```text
VokaLab/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   ├── google-services.json.example
│   └── src/
│       ├── main/java/com/vokalab/app/
│       │   ├── data/          # Remote API, Repository ve Seed katmanları
│       │   ├── di/            # AppContainer
│       │   ├── model/         # User, Product, CartItem, Order, Deezer, Currency
│       │   ├── ui/            # Auth, Catalog, Cart, Profile, Tools, Admin, Theme
│       │   └── util/          # BpmCalculator, ImageCompressionUtil, Formatters
│       └── test/java/com/vokalab/app/
│           ├── AdminRulesTest.kt
│           ├── ApiResponseParsingTest.kt
│           ├── BpmCalculatorTest.kt
│           └── StockAndCartRulesTest.kt
├── firebase/firestore.rules   # Rol tabanlı Cloud Firestore güvenlik kuralları
├── database/firestore_backup.json
├── tools/                     # Node.js Firestore JSON export ve restore araçları
└── docs/proje_raporu.md       # Akademik proje raporu
```

---

## Kurulum ve Çalıştırma

1. Projeyi Android Studio ile açın (`VokaLab`).
2. [Firebase Console](https://console.firebase.google.com/) üzerinde bir proje oluşturup `com.vokalab.app` paket adıyla Android uygulaması ekleyin.
3. İndirilen `google-services.json` dosyasını `app/google-services.json` yoluna yerleştirin (`app/google-services.json.example` şablonunu referans alabilirsiniz).
4. Firebase Console üzerinden **Authentication → Email/Password** yöntemini etkinleştirin ve **Cloud Firestore (`(default)`)** veritabanını oluşturup `firebase/firestore.rules` kurallarını yayınlayın.
5. İlk yönetici hesabını atamak için uygulamadan kayıt olduktan sonra Firestore `users/{uid}` belgesindeki `role` alanını `"ADMIN"` olarak güncelleyin.

### Derleme, Birim Testleri ve Play Store Paketi (AAB)

```powershell
# Debug APK derleme ve tüm birim testlerini çalıştırma
.\gradlew.bat assembleDebug testDebugUnitTest

# Google Play Store dağıtımı için R8/ProGuard optimizasyonlu Release AAB üretme
.\gradlew.bat bundleRelease
```

İmzalı Play Store sürümü için proje kök dizinine `keystore.properties` dosyası (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`) eklenmesi yeterlidir; `app/build.gradle.kts` bu dosyayı otomatik algılar.

---

## Veritabanı Yedekleme ve Geri Yükleme

Proje yedeği `database/firestore_backup.json` dosyasında yer almaktadır. Canlı Firestore veritabanının güncel yedeğini almak veya yedeği yeni bir Firebase projesine aktarmak için:

```powershell
cd tools
npm install
# Firebase Console -> Project Settings -> Service accounts -> Generate new private key
# İndirilen JSON dosyasını tools/serviceAccountKey.json olarak kaydedin
npm run export
# veya geri yüklemek için:
npm run restore
```
