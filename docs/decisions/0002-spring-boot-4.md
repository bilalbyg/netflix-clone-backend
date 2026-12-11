# ADR 0002: Spring Boot 3.x yerine 4.2

- **Durum:** Kabul edildi (proje talimatındaki "Spring Boot 3.x" kararını onayla değiştirir)
- **Tarih:** 2026-12-11

## Bağlam

Proje talimatı Java 21 + Spring Boot 3.x seçmişti. Proje başladığında (Aralık 2026) Spring Initializr yalnızca 4.0–4.2 sürümlerini sunuyordu ve son 3.x hattı olan Spring Boot 3.5'in ücretsiz OSS desteği bitmişti.

## Seçenekler

| Seçenek | Artıları | Eksileri |
|---|---|---|
| **Spring Boot 4.2** | Destekleniyor; Spring Framework 7, Spring Modulith 2.x, Jakarta EE 11; yerleşik API versiyonlama desteği | İnternette 3.x'e göre daha az eğitim ve cevap var; bazı starter'ların adı değişti (ör. `spring-boot-starter-webmvc`) |
| Spring Boot 3.5.x | Orijinal karara ve çoğu eğitime uygun | Artık ücretsiz güvenlik yaması yok; 3 → 4 geçişi zaten ileride gelecekti |

## Karar

Spring Boot **4.2.0**, Java **21** (LTS), Gradle Kotlin DSL (wrapper 9.9.4).

`build.gradle.kts` içinde sabitlenen uyumlu sürümler: Spring Modulith 2.2.0, springdoc-openapi 3.2.1.

## Sonuçlar

- Boot 3 için yazılmış bir eğitimdeki kod çalışmazsa önce Boot 4 geçiş rehberine bakılır (starter adları, Jackson 3, Testcontainers 2 paket adları).
