# Alışveriş Listem v3.3 (Android — Kotlin & Jetpack Compose)

Saf siyah AMOLED tasarımlı, 7/24 canlı aile sunuculu, **Instagram ekran görüntüsünden çevrimdışı tarif okuyan Tarif Kitaplıklı** Android alışveriş listesi uygulaması.

## v3.3 Yenilikleri
- **Instagram SS → Tarif Kitaplığı (Çevrimdışı ML Kit OCR):** Instagram'da beğendiğin herhangi bir tarifi SS alıp Android Paylaş menüsünden *Alışveriş Listem*'e gönderdiğinde (veya uygulama içinden `📚 Kitaplık → SS Seç & Oku` dediğinde) telefon içi OCR metni çevrimdışı okur, Instagram arayüz yazılarını temizler, **Tarif Adı**, **Malzemeler** ve **Yapılışı** olarak ayırır ve orijinal SS ile birlikte kitaplığa kaydeder.
- **Tariften Tek Dokunuşla Sepete Ekle:** Kayıtlı herhangi bir tarifi açıp kişi ölçeğini (`1x–4x`) ayarla, evde olan malzemelerin işaretini kaldır ve tek dokunuşla kalanları alışveriş sepetine ekle.
- **Aile Telefonlarına Özel Optimizasyonlar (Honor 600, Galaxy S21 FE, Xiaomi 13T, Redmi 9T):**
  - *Sıfır Takılmalı Asenkron Görsel Önbelleği (`ImageCache`):* Tüm ürün ve tarif fotoğrafları arka planda (`Dispatchers.IO`) ölçeklenerek açılır; 4 GB RAM'li **Redmi 9T**'de bellek sınırı otomatik düşürülürken **Xiaomi 13T (144Hz)**, **S21 FE (120Hz)** ve **Honor 600** ekranlarında kaydırma akıcı kalır.
  - *`@Immutable` Compose Optimizasyonu:* Değişmeyen satırlar gereksiz yeniden çizilmez.
  - *Cihaz Bazlı 7/24 Arka Plan Optimizasyonu (`DeviceOptimizer`):* HyperOS/MIUI (Xiaomi 13T, Redmi 9T), MagicOS (Honor 600) ve One UI (S21 FE) için doğru Otomatik Başlatma ve Pil Kısıtı ekranlarını tek dokunuşla açar.
