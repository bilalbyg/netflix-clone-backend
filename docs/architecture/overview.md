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

Ayrıntılar: `modules.md`, `data-model.md`, `api.md` ve `video-pipeline.md`, ilgili modül geliştirildikçe yazılır.
