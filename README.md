# netflix-clone-backend

Netflix'in mimarisine adım adım yaklaşan bir öğrenme projesi. v1: modüler monolit (Java 21, Spring Boot 4.2, Spring Modulith).

## Gereksinimler
- JDK 21
- Docker Engine (docker-compose ve Testcontainers için)
- Node 22 veya üstü (yalnızca katalog görselleri scripti için)
- FFmpeg (v1 adım 6'dan itibaren, transkodlama için)

## Çalıştırma
```bash
docker compose up -d --wait   # PostgreSQL :5432, MinIO :9000 (konsol :9001), Mailpit :8025; --wait, sağlıklı olana dek bekler
./gradlew bootRun             # http://localhost:8080
```
- OpenAPI: http://localhost:8080/api-docs · Swagger UI: http://localhost:8080/swagger-ui.html
- Modül yapısı: http://localhost:8080/actuator/modulith
- Mailler: varsayılan olarak Mailpit yakalar, http://localhost:8025. Gerçek posta kutusuna göndermek için `.env.example` dosyasını `.env` olarak kopyala ve doldur.
- Yerel test hesabı: `admin@example.com` / `admin-password`. Yalnızca `local` profilinde oluşur; `bootRun` başka profil verilmediyse bu profili açar, IDE'den başlatırken `local` profilini elle seç. Veritabanı localhost'ta değilse hesap oluşturulmaz. Sunucuda kullanma.

## Testler
| Komut | Ne çalıştırır |
|---|---|
| `./gradlew test` | Docker gerektirmeyen hızlı testler (birim, dilim, mimari) |
| `./gradlew integrationTest` | `@Tag("integration")` ile işaretli, Testcontainers kullanan testler |
| `./gradlew check` | İkisi birden |
| `./gradlew exercises` | Çözülmeyi bekleyen yarış durumu testleri, bilerek kırmızı (`docs/learning/`) |
| `./gradlew jacocoTestReport` | Kapsam raporu: `build/reports/jacoco/` |

## Sorun giderme
| Belirti | Neden ve çözüm |
|---|---|
| Uygulama açılışta `Connection to localhost:5432 refused` hatası verir | PostgreSQL henüz hazır değil (Docker Desktop yeni açıldı veya container yeni başladı). `docker compose up -d --wait` kullan veya `docker compose ps` ile `healthy` olmasını bekle |
| `./gradlew integrationTest` Docker hatası verir | Docker çalışmıyor. `docker version` ile kontrol et |
| `JAVA_HOME` Java 21 değil | JDK 21 (Temurin) kur ve `JAVA_HOME` ayarla |
| `/actuator/modulith` boş döner | Uygulama eski kodla çalışıyor; yeniden başlat |

## Katalog görselleri
```bash
./scripts/load-catalog-images.sh   # indirir, boyutlandırır, MinIO'ya yükler; Node 22+ ve çalışan MinIO ister
```
Yeni kurulumda bir kez çalıştırılır, tekrarı zararsızdır. Çalıştırılmazsa kartlar renkli yer tutucu gösterir. Dört filmin önizleme videosunu da yükler. Kaynak, yazar ve lisanslar: `scripts/catalog-images/manifest.json` ve `previews.json`.

## Örnek videolar
```bash
./scripts/download-sample-videos.sh   # sample-videos/ klasörüne (commit edilmez)
```
Videolar © copyright Blender Foundation | www.blender.org, CC BY.

## Belgeler
- `docs/architecture/`: mimari
- `docs/decisions/`: ADR'ler ([dizin](docs/decisions/README.md))
- `docs/architecture/modules.md`: modüller ve izinli bağımlılıklar
- `docs/learning/`: öğrenme senaryoları
