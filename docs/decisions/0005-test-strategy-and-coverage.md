# ADR 0005: Test stratejisi: hızlı ve entegrasyon testlerinin ayrılması, JaCoCo

- **Durum:** Kabul edildi
- **Tarih:** 2026-12-11

## Bağlam
TDD, saniyeler süren bir geri bildirim döngüsü ister. Testcontainers ile gerçek PostgreSQL, MinIO, ileride Redis ve Kafka başlatmak ise Docker gerektirir ve onlarca saniye sürer. Docker kapalıyken bütün testlerin kırılması TDD'yi yavaşlatır.

## Seçenekler
| Seçenek | Artıları | Eksileri |
|---|---|---|
| **JUnit etiketi `@Tag("integration")` ile iki Gradle görevi** | Tek test kaynak kümesi, basit. `test` Docker'sız, `integrationTest` Docker'lı, `check` ikisi birden | Etiketi unutan entegrasyon testi `test` görevinde kırılır, bu da iyi: hata görünür olur |
| Ayrı kaynak kümesi (`src/integrationTest`) | Sert ayrım | Ek Gradle yapılandırması, test yardımcılarını paylaşmak zor |
| Hepsi tek görevde | En basit | Docker olmadan TDD yapılamaz |

## Karar
- `./gradlew test`: etiketsiz testler. Birim, dilim (`@WebMvcTest`, `@DataJpaTest` Testcontainers kullanmıyorsa) ve mimari testler. Docker gerekmez.
- `./gradlew integrationTest`: `@Tag("integration")` testleri, Testcontainers ile.
- `./gradlew check`: ikisi birden.
- Kapsam: JaCoCo, `./gradlew jacocoTestReport`. Rapor iki görevin çalıştırma verisini birleştirir. Hedef domain ve servis katmanında %80+, amaç değil araç.
- Testcontainers imajları docker-compose ile aynı major sürümde tutulur (PostgreSQL 18).

## Sonuçlar
- Yeni entegrasyon testi yazarken `@Tag("integration")` unutulmamalı. `CLAUDE.md` bunu hatırlatır.
- 2026-12-26: çözülmeyi bekleyen yarış durumu testleri `@Tag("exercise")` taşır ve `check` yerine `./gradlew exercises` ile çalışır. Bilinen kırmızılar yeni bir hatayı gizlemesin diye; çözülünce etiket silinir.
- `jacocoTestReport`, test görevlerine bağımlı değildir; önce testler çalıştırılmalı.
