# Panorama14 — Yüksek Çözünürlüklü Panorama

## Yeni yönlendirme
- %50 saydam dairesel seviye göstergesi; dış daire içinde çapı dış dairenin %20'si olan sabit küçük daire bulunur.
- Ayrı bir hareketli küçük daire eğime göre hareket eder ve sabit daireyle örtüşmesi arttıkça kırmızıdan yeşile geçer; en az %80 örtüşmede yeşil olur.
- Yatay ve dikey kılavuz çizgileri ile ekranın üstündeki turuncu daire kullanılmaz.
- Yalnızca kamera eğimi (pitch/roll) seviye dairesinin rengini belirler; yatay/yön değişimi (yaw) rengini değiştirmez.

## İndirme 1.1.11
[Panorama14-v1.1.11.apk](release/Panorama14-v1.1.11.apk)
- Çekim sırasında önizlemenin sağ üstünde dairesel, dilimli kare ilerleme göstergesi görünür.
- Sarı hedef ve ok, geçerli çekim noktasından sonraki noktaya ilerler; geride kalmış çekim hedefini göstermez.
- Hareketli küçük dairenin içinde sabit daireyle örtüşme yüzdesi gösterilir.
- Sabit daire, hareketli dairenin renk tamamlayıcısı olarak kırmızıda cyan, yeşilde magenta tonunda gösterilir.
- Küçük daireler dış dairenin çapının %25'i olacak şekilde %25 büyütülür.
- Büyük daireyi çevreleyen pusula halkası yaw/yön değişimine göre döner.
- Otomatik çekim yalnızca telefon düz tutulduktan sonra 300 ms istikrar sağlandığında tetiklenir.
- Otomatik çekim, iki seviye dairesi geometrik olarak en az %95 örtüşmeden tetiklenmez.

**Hedef Donanım:** Poco X7 Pro (MediaTek Dimensity 8400, 12 GB RAM, Mali-G720 MC7) • Android 10+

## İndirme
[Panorama14-v1.1.2.apk](release/Panorama14-v1.1.2.apk) (debug anahtarıyla imzalı; başka bir derleme yüklüyse önce kaldırın)

## Özellikler
- **13 MP kareler:** Camera2 ile her kare, 3072×4096'ya en yakın 4:3 sensör çözünürlüğünde JPEG (%98) olarak yakalanır.
- **AE/AWB/AF kilidi:** Panorama başladığında pozlama, beyaz dengesi ve odak kilitlenir. Kalan parlaklık farkı kare kare ölçülüp dengelenir.
- **Sensör destekli otomatik çekim:** Adım açısı, kameranın gerçek görüş açısının %55'idir (~%45 örtüşme). Sağa da sola da dönebilirsiniz. *EK KARE ÇEK* ile elle de kare eklenir.
- **Hizalama:** Jiroskop tahmini, 1/8 ölçekten tam çözünürlüğe inen normalize korelasyonla 1 piksel adımına inceltilir. Dokusuz sahnede jiroskop tahmini kullanılır.
- **GPU:** OpenGL ES 3 ile silindirik projeksiyon. GPU hata verirse aynı işlem CPU'da yapılır.
- **CPU/RAM:** Hizalama ve harmanlama tüm çekirdeklere bölünür. Sonuç 16 satırlık bantlar halinde hesaplanır; Java heap kullanımı panorama genişliğiyle patlamaz.
- **Çıktı:** `DCIM/Panorama14` klasörüne HEIC veya JPEG (%98). 16.384 pikselden geniş panoramalar ya da HEIC kodlayıcının reddettiği boyutlar otomatik olarak JPEG kaydedilir.

## Kullanım
1. Telefonu dik tutun ve **PANORAMA BAŞLAT**'a dokunun.
2. Telefonu kendi ekseni etrafında, yavaşça ve düz çevirin. Kareler otomatik çekilir (en fazla 20 kare).
3. **Birleştir**'e dokunun.

Yakın nesnelerde (yaklaşık 1–2 m) paralaks nedeniyle birleşim izi kalabilir: telefonu kolunuzla taşımak yerine kameranın etrafında döndürün.

## Kod yapısı
| Dosya | Görev |
|---|---|
| `MainActivity.kt` | Arayüz ve çekim akışı |
| `Camera2Controller.kt` | Kamera; tüm durumu tek iş parçacığında |
| `SensorTracker.kt` | Yön (yaw/pitch/roll) ve kapsanan açı |
| `PanoramaEngine.kt` | Açma → warp → hizalama → harmanlama akışı |
| `StitchMath.kt` | Android'den bağımsız panorama matematiği |
| `GpuWarpPipeline.kt` | OpenGL ES silindirik projeksiyon |
| `MediaSaver.kt` | HEIC/JPEG kaydı |

## Derleme
**Android Studio:** Klasörü açın, senkronizasyonu bekleyin, **Build → Build APK(s)**.

**Komut satırı:** `./gradlew assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`

**GitHub Actions:** Her push'ta testler çalışır ve APK derlenir. **Actions** sekmesinde son çalışmayı açıp `Panorama14-debug-apk` dosyasını indirin. Her CI derlemesi farklı bir debug anahtarıyla imzalandığı için, yeni sürümü kurmadan önce eskisini kaldırmanız gerekir.

## Testler
- `./gradlew testDebugUnitTest`: hizalama, harmanlama ve sensör matematiği (cihaz gerekmez).
- `./gradlew connectedDebugAndroidTest`: GPU, EXIF, uçtan uca birleştirme, galeri kaydı ve gerçek kamerayla çekim akışı (telefon veya emülatör gerekir).
