# ADR 0001: Modüler monolit ile başlamak

- **Durum:** Kabul edildi
- **Tarih:** 2026-12-11

## Bağlam

Amaç, Netflix'in gerçek mimarisine adım adım yaklaşmak; ama her teknoloji ancak gerçek bir sorun onu gerektirdiğinde eklenmeli. v1'de tek bir ekip (biz), tek bir deploy ve düşük yük var. Yine de modül sınırlarının (identity, profile, catalog, media, playback, watchparty) ilk günden net olmasını istiyoruz; böylece v3'teki mikroservislere bölünme, kodu çözmek değil taşımak olur.

## Seçenekler

| Seçenek | Artıları | Eksileri |
|---|---|---|
| **Klasik katmanlı monolit** (`controller/service/repository` paketleri) | Başlaması en kolay | Modüller birbirinin içine serbestçe erişir; sınırlar aşınır, sonra bölmek zorlaşır |
| **Modüler monolit (Spring Modulith)** | Tek deploy birimi, tek veritabanı, kolay yerel geliştirme; sınırlar yazılı ve **testlerle doğrulanır**; modüller arası olaylar ileride Kafka'ya taşınmaya hazır | Modül API'lerinde disiplin gerekir; Spring Modulith öğrenilecek bir kütüphane daha |
| **Baştan mikroservisler** | Bağımsız deploy ve ölçekleme | Dağıtık sistem maliyetleri (ağ hataları, veri tutarlılığı, gözlemlenebilirlik, deploy) henüz çözecekleri bir sorun yokken gelir; mikroservislere *neden* ihtiyaç duyulduğunu göremeyiz |

## Karar

v1 **Spring Modulith ile modüler monolit** olarak geliştirilir. Her modül `com.netflixclone` altında doğrudan bir alt pakettir:

```
identity · profile · catalog · media · playback · watchparty · shared
```

Kurallar:
1. Bir modülün en üst paketi onun public API'sidir. Alt paketlerindeki her şey (ör. `catalog.internal`) modüle özeldir.
2. Modüller birbiriyle yalnızca public arayüzler ve uygulama olayları (application events) üzerinden konuşur.
3. `ApplicationModules.of(...).verify()` test olarak çalışır; sınır ihlali build'i kırar.
4. Her modül kendi tablolarının sahibidir; bir modül başka bir modülün tablolarını doğrudan okumaz.

## Sonuçlar

- **+** v1'de hızlı geliştirme ve basit deploy (tek JAR + `docker compose`).
- **+** Sınırlar test edildiği için v3'te modüller aynı çizgilerden servis adayı olur.
- **+** Spring Modulith'in olay yayınlama altyapısı, v2'deki Kafka geçişine uygundur (`@Externalized` olaylar).
- **−** Tüm modüller tek JVM ve tek veritabanını paylaşır: ağır bir transkodlama işi API isteklerini yavaşlatabilir. Bu bilinçli bir tercih ve v2'nin motivasyonu olacak (Senaryo 3).
- **−** Modül kuralları paket isimlendirme disiplinine dayanır; bunu mimari test zorunlu kılar.

## Ne zaman yeniden değerlendirilir

v3: bağımsız deploy veya ölçekleme gerektiğinde (bkz. `docs/next-version-motivation.md`).
