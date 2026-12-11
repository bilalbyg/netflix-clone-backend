# Değişiklik günlüğü

Biçim: [Keep a Changelog](https://keepachangelog.com/), sürümler: [SemVer](https://semver.org/).

## [Yayınlanmadı]

### Eklendi
- Proje iskeleti: Java 21, Spring Boot 4.2, Gradle Kotlin DSL, Spring Modulith, springdoc-openapi, Flyway, JaCoCo.
- PostgreSQL 18 ve MinIO içeren `docker-compose.yml`.
- Blender Foundation açık filmleri için `scripts/download-sample-videos.sh`.
- ADR 0001 (modüler monolit), 0002 (Spring Boot 4.2), 0003 (MinIO imajı), 0004 (mimari testler).
- Yedi modül için `package-info.java` bildirimleri ve izinli bağımlılıklar.
- Mimari testler: Modulith `verify()`, ihlal koruma testi, ArchUnit `shared` kuralı.
