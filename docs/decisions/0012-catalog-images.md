# 0012: Katalog görselleri MinIO'da, bir script ile yüklenir

## Durum
Kabul edildi (2026-12-27)

## Bağlam
71 başlığın görseli gerekiyor. Git'e konursa depo şişer, uygulamadan yüklemek için de S3 istemcisi gerekir; o iş 6. adımda (`media`) yapılacak. Görseller web'de herkese açık afişlerdir, gizli değildir.

## Seçenekler
- Görselleri frontend'de `public/` altında tutmak: basit, ama ikili dosyalar git'e girer ve nesne deposu öğrenilmez.
- Java'dan yüklemek: S3 istemcisi kararını öne alır.
- `mc` ve ImageMagick ile kabuk scripti: iki araç daha kurulur, Windows'ta zahmetlidir.
- Node scripti, `sharp` ve `minio` paketleriyle: Node frontend için zaten kurulu, `sharp` hazır ikili dosyayla gelir.

Bucket erişimi için: herkese açık okuma, süreli imzalı adres veya backend üzerinden aktarma. Son ikisi gizli içerik içindir ve uygulamada S3 istemcisi ister.

## Karar
- `scripts/catalog-images/` kendi `package.json` dosyası olan ayrı bir araçtır, uygulamanın bağımlılığı değildir.
- `manifest.json` tek kaynaktır: başlık, dosya, kaynak sayfası, yazar, lisans, SHA-256 ve kırpma odağı. İndirilen dosyanın özeti tutmazsa yüklenmez.
- Nesnenin üst verisinde kaynağın ve işlemenin parmak izi durur; değişmeyen görsel atlanır.
- `catalog-images` bucket'ında anonim kullanıcıya yalnızca `s3:GetObject` açıktır. Listeleme ve yazma kapalıdır.
- Veritabanında göreli yol durur: `/images/catalog-images/<dosya>.webp`. Hangi sunucunun yanıtladığı dağıtım ayarıdır; yerelde Vite proxy'si MinIO'ya yönlendirir.
- `image_credit` yalnızca lisans atıf istiyorsa (CC BY) doludur ve kartta gösterilir. CC0 ve kamu malı görsellerde boştur.

## Sonuçlar
- Yeni kurulumda script bir kez çalıştırılır. Çalıştırılmazsa kartlar renkli yer tutucu gösterir.
- Kaynak site bir dosyayı değiştirir veya silerse script o görselde durur, yenisi seçilip manifest güncellenir.
- Görsel değişince aynı ad kalır; tarayıcı eskisini en fazla bir saat gösterir.
- Manifest ile veritabanı `CatalogImagesTest` ile karşılaştırılır.
- Video ve HLS bucket'ları bu karara girmez, 6. adımda ayrıca kararlaştırılır.
