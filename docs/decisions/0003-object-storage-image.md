# ADR 0003: MinIO container imajı: `chainguard/minio`

- **Durum:** Kabul edildi
- **Tarih:** 2026-12-11

## Bağlam

Videolar ve HLS segmentleri MinIO'da (S3 uyumlu nesne deposu; Netflix Open Connect'teki origin deposunun rolünü oynar) saklanır. Resmi `minio/minio` imajı Docker Hub'dan kaldırıldı: MinIO, community sürümünü artık yalnızca kaynak kod olarak dağıtıyor.

## Seçenekler

| Seçenek | Artıları | Eksileri |
|---|---|---|
| **`chainguard/minio`** | Aynı MinIO sunucusu; düzenli yeniden derlenen, minimal imaj | Ücretsiz katman yalnızca `latest` etiketini yayınlar; sürüm sabitlenemez, build'ler tam tekrarlanabilir değildir |
| SeaweedFS / Garage / diğer S3 uyumlu depolar | Resmi imaj, sabitlenebilir sürümler | Kararı değiştirir; S3 kapsamı ve yönetim araçları biraz farklı |
| MinIO'yu kaynaktan derlemek | Sürüm tamamen bizim kontrolümüzde | Kendi imajımızın bakımını yapmamız gerekir |

## Karar

docker-compose ve Testcontainers `chainguard/minio:latest` kullanır. Uygulama depoya yalnızca S3 API'si üzerinden erişir; bu yüzden depoyu ileride değiştirmek bir konfigürasyon değişikliğidir.

## Sonuçlar

- `latest` kırıcı bir değişiklik getirirse digest ile sabitlenir (`chainguard/minio@sha256:...`) veya SeaweedFS'e geçilir.
