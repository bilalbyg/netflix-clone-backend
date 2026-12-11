# Mimari genel bakış (v1)

v1 bir **modüler monolittir** (bkz. [ADR 0001](../decisions/0001-modular-monolith.md)): tek bir Spring Boot uygulaması, tek bir PostgreSQL veritabanı ve video dosyaları için MinIO.

```
[Web (React)]   [Mobil (React Native)]
        \            /
      REST /api/v1/...  (OpenAPI sözleşmesi: /api-docs)
               |
   ┌──── netflix-clone-backend ─────────────────────────────┐
   │ identity · profile · catalog · media · playback ·       │
   │ watchparty · shared                                     │
   └─────────────────────────────────────────────────────────┘
         |                       |
     PostgreSQL               MinIO (S3)
     (Flyway)                 orijinaller + HLS segmentleri
```

| Modül | Sorumluluk |
|---|---|
| identity | Kayıt, giriş, JWT (access + dönen refresh token), cihazlar |
| profile | Hesap başına en fazla 5 profil |
| catalog | Film, dizi, sezon, bölüm, tür |
| media | Video yükleme, MinIO, transkodlama (FFmpeg → HLS) |
| playback | Oynatma oturumu, izleme ilerlemesi, eşzamanlı ekran limiti |
| watchparty | Ortak izleme odası (öğrenme senaryosu 1) |
| shared | Ortak tipler, hata yönetimi (RFC 9457 Problem Details) |

Modül sınırları testlerle korunur ([modules.md](modules.md), [ADR 0004](../decisions/0004-architecture-tests.md)). Ayrıntılar: `modules.md`, `data-model.md`, `api.md` ve `video-pipeline.md`, ilgili modül geliştirildikçe yazılır.

## Sonraki adımlar için notlar
- Spring Security eklenince (identity, adım 3) `/api-docs`, `/swagger-ui.html` ve `/actuator/health` için izin kuralı gerekir; aksi halde OpenAPI üretimi ve `npm run gen:api` kırılır.
- Spring Modulith olay yayın kaydı (JPA) şimdilik kapalı. Outbox ve modüller arası olaylar gerektiğinde `spring-modulith-starter-jpa` eklenir (v2, senaryo 5).
- springdoc uç noktaları üretim ortamında kapatılmalı (`springdoc.api-docs.enabled=false`); v6'da ele alınır.
