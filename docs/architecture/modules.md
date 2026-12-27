# Modüller

Her modül `com.netflixclone.<modül>` paketidir. Üst paketi public API'dir. Alt paketleri (örn. `catalog.internal`) modüle özeldir. Bağımlılık kuralları her paketin `package-info.java` dosyasında `@ApplicationModule(allowedDependencies = ...)` ile yazılıdır ve testlerle doğrulanır ([ADR 0004](../decisions/0004-architecture-tests.md)).

| Modül | Sorumluluk | İzinli bağımlılık |
|---|---|---|
| shared | Ortak tipler, hata yönetimi (RFC 9457). Açık modül | yok |
| identity | Kayıt, giriş, JWT, cihaz. Public API: `SignedInAccount` | shared |
| profile | Hesap başına en fazla 5 profil | identity, shared |
| catalog | Film, dizi, sezon, bölüm, tür | shared |
| media | Video yükleme, MinIO, FFmpeg HLS | catalog, shared |
| playback | Oturum, ilerleme, ekran limiti | profile, catalog, media, shared |
| watchparty | Ortak izleme odası | playback, profile, shared |

```
watchparty ──► playback ──► media ──► catalog
     │            │  └────► catalog       │
     └──► profile ◄┘                      │
            │                             │
            ▼                             ▼
         identity ─────────────────────► shared
```

Oklar tek yönlüdür, döngü yasaktır. v3'te her ok bir servisler arası çağrıya dönüşür.

## Kurallar
1. Başka modülün alt paketine (`X.internal`) erişilmez.
2. Modüller birbirini public arayüz ve olaylarla kullanır.
3. Her modül kendi tablolarının sahibidir.
4. `shared` hiçbir iş modülüne bağımlı olamaz.

## Testler
- `ModuleStructureTest`: modüllerin bulunması, `verify()`, ihlalin yakalandığını kanıtlayan koruma testi
- `SharedModuleRulesTest`: ArchUnit kuralı
