# Takip Analiz

Instagram'ın resmi veri dışa aktarımı (`ZIP` / `JSON`) ile seni geri takip etmeyen hesapları **şifresiz, çevrimdışı ve güvenli** şekilde analiz eden kişisel Android uygulaması (**Kotlin + Jetpack Compose + Material 3**).

> Uygulamada `INTERNET` izni yoktur. Hiçbir veri telefonundan çıkmaz.

## Özellikler

- **ZIP / JSON İçe Aktarma:** Meta Hesaplar Merkezi'nden indirilen `ZIP` dosyasını veya ayrı `following.json` + `followers_*.json` dosyalarını destekler (klasik şema ve yeni `title` / `_u/` şeması dahil).
- **Örnek Veri:** Gerçek arşivi indirmeden önce uygulamayı hemen denemek için yerleşik örnek veri seti.
- **Analiz Sekmeleri:**
  - **Takip Etmeyen** (bekleyen / tümü / çıkarılan / korunan filtreleri)
  - **Yeni Çıkan** (önceki ZIP yüklemesiyle fark hesabı)
  - **Hayranlar** (seni takip edip senin etmediklerin)
  - **Karşılıklı** takipler
- **Elle Çıkarma Hedefi:** Ana ekrandaki **Bugünkü Çıkarma Hedefi** kartına dokunarak `1 – 5000` arasında istediğin günlük sayıyı belirleyebilirsin.
- **Hızlı Sıra (`Sıradakini Aç`):** Bekleyen profilleri tek tek Instagram'da açar; döndüğünde tek dokunuşla **Çıkarıldı**, **Koru** (beyaz liste) veya **Geç** dersin.
- **Samsung Güvenli Klasör Uyumluluğu:** Ayarlar → **Profil Açma Yöntemi** üzerinden `Instagram Uygulaması`, `Uygulama Seçici` veya `Tarayıcı` modları seçilebilir. (Doğrudan Güvenli Klasör içindeki Instagram'ı açmak için APK'yı Güvenli Klasör içine de eklemen yeterlidir.)
- **Arka Plan Hatırlatıcıları (`WorkManager`):** Günlük kota bildirimi ve 7 / 14 / 30 günlük yeni ZIP indirme hatırlatması.
- **Açık / Koyu / Sistem Tema** (Material 3).

## Proje Yapısı

```text
takip-analiz/
├── app/src/main/java/com/takipanaliz/app/
│   ├── MainActivity.kt          # SAF dosya seçiciler, bildirim izni, profil açma modları
│   ├── MainViewModel.kt         # Durum yönetimi, arama/sıralama/filtre, hızlı sıra
│   ├── data/
│   │   ├── Models.kt            # Veri modelleri ve ayar enum'ları
│   │   ├── InstagramParser.kt   # ZIP & JSON ayrıştırıcı + örnek veri
│   │   └── LocalStore.kt        # Atomik yerel JSON depolama
│   ├── worker/
│   │   └── ReminderWorker.kt    # WorkManager bildirim zamanlayıcı
│   └── ui/
│       ├── TakipAnalizApp.kt    # Jetpack Compose ana ekranları
│       ├── Dialogs.kt           # Özel limit, ayarlar, rehber ve Güvenli Klasör ipucu
│       └── theme/Theme.kt       # Material 3 açık/koyu tema
└── app/src/test/java/com/takipanaliz/app/data/
    └── InstagramParserTest.kt   # Ayrıştırıcı birim testleri
```

## Derleme

1. Projeyi **Android Studio** ile aç veya komut satırından çalıştır:
   ```bash
   gradle testDebugUnitTest assembleRelease
   ```
2. Çıktı APK: `app/build/outputs/apk/release/app-release.apk`
   *(Kişisel kurulum için debug anahtarıyla imzalanmıştır; Android 8.0+ / API 26–35 destekler.)*

## Lisans

Kişisel kullanım için hazırlanmıştır.
