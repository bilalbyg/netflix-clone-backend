# Yarış durumları: doğrulama kodu ve bütün cihazlardan çıkış

İki alıştırma. Kod çalışıyor ama aynı anda gelen isteklerde hatalı; testler bunu gösteriyor ve şu an **kırmızı**. Üçüncü alıştırma: [password-reset-race.md](password-reset-race.md).

```bash
./gradlew integrationTest --tests "*VerificationCodeRaceTest"
./gradlew integrationTest --tests "*SignOutEverywhereMeetsRefreshTest"
./gradlew integrationTest --tests "*PasswordResetRaceTest"
```

## Alıştırma 1: beşten fazla tahmin
**Dosya:** `VerifyEmail.verify`

Kod 6 haneli, yani 1.000.000 olasılık var. Güvenlik "kod başına en fazla 5 yanlış" kuralına dayanıyor.

```
zaman   istek A                 istek B
  1     attempts oku -> 0
  2                             attempts oku -> 0
  3     yanlış, 1 yaz
  4                             yanlış, 1 yaz      <- 2 olmalıydı
```

Sorular:
1. Kritik bölge hangi satırda başlar, hangi satırda biter?
2. `LoginAttempts`'teki gibi `synchronized` kullansan ne eksik kalırdı? (İpucu: kilit ne zaman bırakılır, commit ne zaman olur?)
3. Hangi satırı kilitlemek yeterli?
4. Aynı doğru kod aynı anda iki kez gelirse (iki sekme) ikincisi "kodun süresi doldu" cevabını alır, oysa hesap doğrulandı. Kilidi aldıktan sonra neyi yeniden sormalısın?
5. Sayacı `attempts = attempts + 1` yapmak tek başına yeter mi? Beş sınırını kim kontrol ediyor?

## Alıştırma 2: kapanmayan oturum
**Dosya:** `EndAccountSessions` (iki metot)

Kullanıcı "tüm cihazlarda oturumu kapat" diyor. O anda bir cihaz token'ını yeniliyor:

```
zaman   yenileme (cihaz satırı kilitli)     tüm cihazlardan çıkış
  1     eski token'ı kullanıldı yap
  2     yeni token ekle
  3                                         delete ... bekliyor
  4     COMMIT
  5                                         eski token'ı siler, YENİ token'ı görmez
```

Çalınmış bir cihaz böylece açık kalabilir.

Sorular:
1. `delete` neden yeni eklenen satırı görmedi? (İpucu: cümle başladığı andaki veriyi görür.)
2. `RefreshSession` ve `StartSession` hangi satırı kilitliyor? Sen de aynı kilidi alırsan ne değişir?
3. Birden fazla cihaz satırı kilitliyorsun. İki istek bunları farklı sırayla kilitlerse ne olur? Sırayı nasıl sabitlersin?

## Sonuçlarım

(Çözdükten sonra buraya kendi cümlelerinle yaz.)
