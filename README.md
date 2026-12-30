# Alışveriş Listem v3.6 (Android — Kotlin & Jetpack Compose)

Saf siyah AMOLED tasarımlı, ~3–5 MB hafifliğinde, 7/24 canlı aile sunuculu ve çoklu Instagram SS okuyabilen Tarif Kitaplıklı Android alışveriş listesi uygulaması.

## v3.6 Yenilikleri
- **Agresif APK Boyut Optimizasyonu (~44 MB → ~3–5 MB):**
  - ML Kit OCR, 25 MB gömülü kütüphane yerine Google Play Services dinamik modülüne (`play-services-mlkit-text-recognition`) taşındı.
  - Ağır `material-icons-extended` kütüphanesi kaldırılıp yalnızca kullanılan ikonları içeren hafif `AppIcons.kt` eklendi.
  - `arm64-v8a` ABI filtresi, `tr/en` kaynak filtresi, R8 tam modu (`android.enableR8.fullMode=true`) ve paketleme temizliği etkinleştirildi.
- **7 Farklı Saf AMOLED Renk Paleti:** Üst 3 nokta menüsünden **Renk paleti** seçimiyle *Turkuaz, Okyanus, Zümrüt, Mor Gece, Mercan, Kehribar* ve *Nothing Kızıl* vurguları arasında anında geçiş (arka plan her zaman saf `#000000` AMOLED kalır, alınan tam liste PNG ekran görüntüsü de seçili palete uyar).
- **Daha Sade Alt Çubuk:** Sol alttaki kategori seçici kaldırıldı; ürünler yazarken otomatik kategorize edilirken alttaki **Birim** ve **Katalog & Tarifler** tuşları daha ferah hale getirildi.
- **Aile Telefonlarına Özel Optimizasyon:** **Honor 600** (MagicOS), **Galaxy S21 FE** (One UI), **Xiaomi 13T** (HyperOS) ve **Nothing Phone (1)** (Nothing OS) için özel 7/24 arka plan/pil kısayolları ve 120/144 Hz akıcı kaydırma.
