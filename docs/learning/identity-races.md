# Yarış durumları: doğrulama kodu, bütün cihazlardan çıkış ve giriş

Üç alıştırma. Kod çalışıyor ama aynı anda gelen isteklerde hatalı; 1 ve 2 için testler bunu gösteriyor ve şu an **kırmızı**, 4 için testi sen yazacaksın. `./gradlew check` onları çalıştırmaz; birini çözünce testindeki `@Tag("exercise")` satırını sil. Üçüncü alıştırma: [password-reset-race.md](password-reset-race.md).

```bash
./gradlew exercises --tests "*VerificationCodeRaceTest"
./gradlew exercises --tests "*SignOutEverywhereMeetsRefreshTest"
./gradlew exercises --tests "*PasswordResetRaceTest"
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

## Alıştırma 4: eski parolayla açılan oturum
**Dosya:** `AuthController.login`, yani `VerifyCredentials.verify` ve ardından `StartSession.start`

Biri eski parolayı biliyor. Hesabın sahibi parolasını tam o sırada sıfırlıyor:

```
zaman   giriş (eski parola)              parola sıfırlama
  1     parola özeti oku, doğru
  2                                      yeni parolayı yaz
  3                                      bütün oturumları sil
  4                                      COMMIT
  5     yeni cihaz ve token ekle, COMMIT  <- eski parolayla açık oturum
```

Sorular:
1. Parola kontrolü ile oturum açma neden aynı kritik bölgede değil? İkisini tek `@Transactional` metoda almak tek başına yeter mi?
2. Alıştırma 2'deki cihaz satırı kilidi burada neden yetmez? (İpucu: saldırganın cihazı ilk kez giriş yapıyor.)
3. Giriş, parola değiştirme ve sıfırlama hangi ortak satırı kilitleyebilir?
4. Giriş kilidi aldıktan sonra neyi yeniden kontrol etmeli? BCrypt yavaştır; kilidi tutarken yeniden hesaplamadan bunu nasıl anlarsın?
5. Hem bu satırı hem cihaz satırlarını kilitleyen istekler hangi sırayla kilitlemeli ki deadlock olmasın?
6. Testte iki isteği tam 1. ve 5. adımlar arasında nasıl durdurursun? (İpucu: `SignOutEverywhereMeetsRefreshTest` nasıl yapıyor?)

## Sonuçlarım

(Çözdükten sonra buraya kendi cümlelerinle yaz.)
