# Alışveriş Listem (Android — Kotlin & Jetpack Compose)

Sade, hızlı, tamamen çevrimdışı çalışan ve Material 3 arayüzlü Android alışveriş listesi uygulaması.

## Özellikler
- Hızlı ürün ekleme, otomatik Türkçe kategori tahmini, birim/not desteği
- Kategori filtre çipleri ve animasyonlu ilerleme çubuğu
- Dokunarak alındı işaretleme, açılır/kapanır Alınanlar bölümü
- `−` / `+` miktar kontrolü, ürüne dokunarak düzenleme
- Geri al (Undo) destekli silme
- Koyu / Aydınlık tema seçimi
- Android paylaşım menüsüyle WhatsApp/Mesajlar paylaşımı
- `SharedPreferences` + JSON ile kalıcı yerel kayıt (internet izni gerektirmez)

## Otomatik APK Derleme (GitHub Actions)
Bu proje GitHub'a yüklendiğinde `.github/workflows/build-apk.yml` otomatik çalışır ve yaklaşık 2 dakikada `AlisverisListem.apk` dosyasını üretir:

1. **Releases** bölümünden doğrudan `AlisverisListem.apk` dosyasına dokunup indirebilirsin (ZIP açmana gerek kalmaz).
2. Alternatif olarak **Actions → Build Android APK → Artifacts** altından da indirebilirsin.

## Yerel Derleme (Android Studio)
Projeyi Android Studio'da açıp doğrudan telefonunda çalıştırabilir veya `Build → Build APK(s)` ile derleyebilirsin.
