# Değişiklik günlüğü

Biçim: [Keep a Changelog](https://keepachangelog.com/), sürümler: [SemVer](https://semver.org/).

## [Yayınlanmadı]

### Düzeltildi
- Oturum açılamazsa kayıt geri alınır, yarım kalan hesap oluşmaz.
- `Session` ve `SessionResponse` metne çevrilince token göstermez.
- Parolasını sıfırlayan kullanıcı, önceki yanlış denemeler yüzünden 429 almadan giriş yapabilir.
- `bootRun`, ortamdan veya komut satırından verilen profili ezmez. Yerel test hesabı yalnızca localhost'taki veritabanında oluşur.

### Değişti
- `GET /api/v1/catalog/rows` sayfalı: düz liste yerine `items` ve `nextCursor` döner, varsayılan 10 sıra (ADR 0016). Geriye uyumsuz, web ile birlikte değişti.

### Eklendi
- `GET /api/v1/catalog/movies` ve `/catalog/series`: cursor sayfalamalı listeler (`V20`, ADR 0016). `/{id}` uçları telif atfıyla detayı, dizilerde sezon ve bölümleri döner.
- `catalog`: `genre`, `season` ve `episode` tabloları, Caminandes'in üç bölümü (`V19`, ADR 0015). API yanıtları değişmedi.
- Profiller: `GET` ve `POST /api/v1/profiles`, hesap başına en fazla 5 (`V18`, ADR 0014). Aynı anda gelen isteklerde sınır henüz aşılabiliyor, açık alıştırma.
- Kart önizlemesi: `/catalog/rows` ve `/catalog/trending` kartları `previewUrl`, `previewCredit`, `releaseYear` ve `seasonCount` taşır (`V17`). Dört Blender filminin videosu `catalog-previews` bucket'ında, diğerlerinde boş (ADR 0013).
- Bütün film ve dizilerin kendi kapak görseli var (`V16`). Görseller MinIO'daki `catalog-images` bucket'ında durur, `./scripts/load-catalog-images.sh` yükler; kaynak ve lisanslar `scripts/catalog-images/manifest.json` içinde (ADR 0012).
- `GET /api/v1/catalog/rows` ve `/catalog/trending` kartları `imageCredit` taşır: yalnızca lisansı atıf isteyen görsellerde dolu.
- E-posta doğrulama: kayıtta 6 haneli kod gönderilir, `account.email_verified_at` doğrulanan hesapları ayırır (`V14`, ADR 0010).
- İstek koruması: katalog doğrulanmış hesap ister, `GET /api/v1/me` eklendi (ADR 0009). Ziyaretçiler için `GET /api/v1/catalog/trending`.
- Parola değiştirme, maille parola sıfırlama (`V15`) ve bütün cihazlardan çıkış.
- `docker-compose.yml` içinde Mailpit; gerçek mail için `.env.example`.
- `./gradlew exercises`: çözülmeyi bekleyen yarış durumlarının testleri, `check` dışında.
- Deneme sınırları, aşılınca 429 (`too_many_attempts`): girişte adres ve e-posta başına 15 dakikada 5, adres başına 50, e-posta başına 100; kayıtta adres başına saatte 10; parola değiştirme ve mail isteme de sınırlıdır. Sayaçlar bellekte durur, süresi dolanlar silinir (ADR 0011).
- Yanıtı kaybolan yenileme 20 saniye içinde aynı token ile tekrarlanabilir (`V13`).
- Giriş ve kayıt, tarayıcının cookie'sindeki eski oturumu da kapatır.
- `POST /api/v1/auth/refresh`: tek kullanımlık refresh token ile oturumu yeniler; kullanılmış token gelirse cihazın oturumunu kapatır (`V12`).
- `POST /api/v1/auth/logout`: cihazın refresh token'larını ve cookie'sini siler, 204 döner.
- Yerel test hesabı `admin@example.com` / `admin-password`: yalnızca `local` profilinde, açılışta oluşur. `./gradlew bootRun` bu profili açar; jar ve testler açmaz.
- İstek dili `Accept-Language` başlığından belirlenir (tr, en, fr; ADR 0008). `/catalog/featured` ve `/catalog/rows` istenen dilde döner; örnek katalog en ve fr çevirileriyle gelir.
- `docker-compose.yml` içinde pgAdmin, http://localhost:5050 (ADR 0007).
- `catalog`: ayrı `movie` ve `series` tabloları, örnek veri ve `GET /api/v1/catalog/featured` (ADR 0006). Banner için tür, yıl, yaş sınırı, görsel ve sezon sayısı sütunları; öne çıkan içerik Caminandes.
- `catalog`: anasayfa sıraları `GET /api/v1/catalog/rows` ve uydurma yer tutucu içerikler; devam et, bölüm ve Top 10 düzenleri, Listem.
- Proje iskeleti: Java 21, Spring Boot 4.2, Gradle Kotlin DSL, Spring Modulith, springdoc-openapi, Flyway, JaCoCo.
- PostgreSQL 18 ve MinIO içeren `docker-compose.yml`.
- Blender Foundation açık filmleri için `scripts/download-sample-videos.sh`.
- ADR 0001 (modüler monolit), 0002 (Spring Boot 4.2), 0003 (MinIO imajı), 0004 (mimari testler).
- Yedi modül için `package-info.java` bildirimleri ve izinli bağımlılıklar.
- Mimari testler: Modulith `verify()`, ihlal koruma testi, ArchUnit `shared` kuralı.
