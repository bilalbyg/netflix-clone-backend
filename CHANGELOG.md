# Değişiklik günlüğü

Biçim: [Keep a Changelog](https://keepachangelog.com/), sürümler: [SemVer](https://semver.org/).

## [Yayınlanmadı]

### Eklendi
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
