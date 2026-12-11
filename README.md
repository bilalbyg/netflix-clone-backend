# netflix-clone-backend

Netflix'in mimarisine adım adım yaklaşan bir öğrenme projesi. v1: modüler monolit (Java 21, Spring Boot 4.2, Spring Modulith).

## Gereksinimler
- JDK 21
- Docker Engine (docker-compose ve Testcontainers için)
- FFmpeg (v1 adım 6'dan itibaren, transkodlama için)

## Çalıştırma
```bash
docker compose up -d          # PostgreSQL :5432, MinIO :9000 (konsol :9001)
./gradlew bootRun             # http://localhost:8080
```
- OpenAPI: http://localhost:8080/api-docs · Swagger UI: http://localhost:8080/swagger-ui.html
- Modül yapısı: http://localhost:8080/actuator/modulith

## Testler
| Komut | Ne çalıştırır |
|---|---|
| `./gradlew test` | Docker gerektirmeyen hızlı testler (birim, dilim, mimari) |
| `./gradlew integrationTest` | `@Tag("integration")` ile işaretli, Testcontainers kullanan testler |
| `./gradlew check` | İkisi birden |
| `./gradlew jacocoTestReport` | Kapsam raporu: `build/reports/jacoco/` |

## Örnek videolar
```bash
./scripts/download-sample-videos.sh   # sample-videos/ klasörüne (commit edilmez)
```
Videolar © copyright Blender Foundation | www.blender.org, CC BY.

## Belgeler
- `docs/architecture/`: mimari
- `docs/decisions/`: ADR'ler
- `docs/learning/`: öğrenme senaryoları
