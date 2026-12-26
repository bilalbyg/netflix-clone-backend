# Yarış durumu: aynı sıfırlama token'ı iki kez

Bu taslağı elle yazacağız. Kod iskeletlerinde `TODO` olan yerler sende.

**Durum:** Adım 1 (`PasswordResetRaceTest`, kırmızı) ve adım 2 (`ResetPassword.reset`, bilerek hatalı) hazır. Sıra adım 3'te. Öteki iki alıştırma: [identity-races.md](identity-races.md).

## Problem

Saf (naif) akış üç ayrı adımdır:

1. Token'ı oku.
2. `usedAt == null` ise devam et.
3. Parolayı değiştir, `usedAt` yaz.

İki istek aynı anda gelirse ikisi de 2. adımı geçebilir:

```
zaman   istek A                    istek B
  1     SELECT  -> used_at null
  2                                SELECT  -> used_at null
  3     parola = "A-parolasi"
  4                                parola = "B-parolasi"
  5     used_at = now, COMMIT
  6                                used_at = now, COMMIT
```

İkisi de `204` alır, sonda kalan parola hangisinin geç commit ettiğine bağlıdır. Buna **check-then-act** yarışı denir.

Düşün: `@Transactional` eklemek neden tek başına yetmez? (İpucu: PostgreSQL'in varsayılan izolasyon seviyesi `READ COMMITTED`.)

## Adım 1: kırmızı test

`src/test/java/com/netflixclone/identity/PasswordResetRaceTest.java`, `@Tag("integration")`.

Teste `@Transactional` **koyma**: diğer thread'ler commit edilmemiş veriyi göremez. Veriyi testten sonra kendin temizle.

```java
@Test
void should_reset_the_password_only_once_when_the_same_token_arrives_twice() throws Exception {
    // Given: bir hesap ve geçerli bir token
    // TODO

    int threads = 2;
    ExecutorService pool = Executors.newFixedThreadPool(threads);
    CountDownLatch ready = new CountDownLatch(threads);
    CountDownLatch start = new CountDownLatch(1);

    // When: iki thread hazır olur, sonra aynı anda bırakılır
    // TODO her görev: ready.countDown(); start.await(); sıfırlamayı çağır; başarılı mı döndür
    // TODO ready.await(); start.countDown(); Future sonuçlarını topla

    // Then: tam olarak 1 başarılı, 1 reddedilmiş
    // TODO
}
```

Soru: `ready` ve `start` neden ayrı iki latch? Tek latch olsaydı ne kaçardı?

Test bazen yeşil çıkabilir, çünkü yarış penceresi dardır. Kırmızıyı güvenilir yapmanın yolları: `@RepeatedTest`, ya da okuma ile yazma arasına yalnızca testte devreye giren bir bekleme noktası koymak. İkincisini birlikte tasarlarız.

## Adım 2: naif servis (bilerek hatalı)

```java
@Transactional
void reset(String rawToken, String newPassword) {
    // TODO token özetiyle kaydı oku
    // TODO süresi geçmiş veya kullanılmışsa reddet
    // TODO parolayı değiştir, usedAt yaz
}
```

Testi çalıştır ve **kırmızı olduğunu gör**.

## Adım 3: çözüm

Üç yaklaşımı karşılaştır, birini seç:

| Yaklaşım | Fikir | Sorulacak soru |
|---|---|---|
| Atomik koşullu `UPDATE` | Kontrol ve yazma tek SQL cümlesi; etkilenen satır sayısına bak | Token'ın süresi nerede kontrol edilir? |
| Kötümser kilit | `SELECT ... FOR UPDATE` (`@Lock(PESSIMISTIC_WRITE)`) | İkinci istek beklerken ne olur, uyanınca ne görür? |
| İyimser kilit | `@Version` sütunu | Kaybeden istek hangi hatayı alır, `400`'e nasıl çevrilir? |

```java
// TODO seçtiğin yaklaşımın repository metodu
```

## Adım 4: düşün

- Parola güncellemesi ile token tüketimi neden aynı transaction'da olmalı?
- Uygulama iki instance çalışsa seçtiğin çözüm hâlâ geçerli mi? `synchronized` geçerli olur muydu?
- Aynı desen refresh token yenilemede ve 4 ekran sınırında (Senaryo 2) nerede çıkar?

## Sonuçlarım

(Çözdükten sonra buraya kendi cümlelerinle yaz.)
