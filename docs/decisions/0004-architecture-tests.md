# ADR 0004: Mimari testler: Modulith verify ve ArchUnit birlikte

- **Durum:** Kabul edildi
- **Tarih:** 2026-12-11

## Bağlam

ADR 0001 ile modül sınırlarına karar verdik. Sınırlar yalnızca belgede yazarsa zamanla aşınır. Bir ihlali kod incelemesinde yakalamak insana bağlıdır. İhlalin **build'i kırması** gerekir.

## Seçenekler

| Seçenek | Artıları | Eksileri |
|---|---|---|
| **Yalnızca Spring Modulith `verify()`** | Ek bağımlılık yok, modül API'si ve `allowedDependencies` ile uyumlu | Yalnızca Modulith'in bildiği kuralları kontrol eder; kendi özel kurallarımızı yazamayız |
| **Modulith `verify()` + ArchUnit** | Genel kurallar `verify()` ile, özel kurallar ArchUnit ile. ArchUnit zaten Modulith'in içinde kullanılıyor | Bir test bağımlılığı daha (`archunit-junit5`) ve iki yerde kural |
| Yalnızca ArchUnit | Tam esneklik | Modulith'in modül modelini (iç paket, izinli bağımlılık, döngü) kendimiz yeniden yazmamız gerekir |

## Karar

İkisi birlikte:

1. **`ApplicationModules.verify()`** (`ModuleStructureTest`): yedi modülün bulunması, iç pakete erişim, döngü ve `package-info.java` içindeki `allowedDependencies` ihlalleri.
2. **ArchUnit** (`SharedModuleRulesTest`): `shared` hiçbir iş modülüne bağımlı olmaz.
3. **Koruma testi:** `archfixture.violation` altındaki sahte bir uygulamada modül `a`, `b.internal` paketine erişir; testin `verify()` hatası beklemesi, doğrulamanın "her zaman yeşil" olmadığını kanıtlar. Sahte uygulama `com.netflixclone` dışında durur, gerçek tarama onu görmez.

Bağımlılık yönleri `docs/architecture/modules.md` içinde.

## Sonuçlar

- **+** Sınır ihlali `./gradlew test` ile (Docker'sız) saniyeler içinde yakalanır.
- **+** Modül bağımlılıkları kodda (`package-info.java`) yazılı, belge ile kod ayrışmaz.
- **−** `SharedModuleRulesTest` şu an `allowEmptyShould(true)` ile çalışır çünkü `shared` henüz sınıf içermiyor. Sınıf eklendiğinde kural gerçek bir koruma olur (mutasyon kontrolüyle doğrulandı).
- **−** Modulith test sınıflarını taramaz; sahte uygulama için `ImportOption` ile test sınıfları ayrıca içe aktarılır.
