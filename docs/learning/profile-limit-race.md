# Yarış durumu: altıncı profil

**Dosya:** `profile/internal/CreateProfile.java`, `create`. Kod çalışıyor ama aynı anda gelen isteklerde sınırı aşıyor. Test bunu gösteriyor ve şu an **kırmızı**: 4 profilli hesaba 10 istek aynı anda gelince 10'u da 201 alıyor, oysa yalnızca biri almalıydı.

```bash
./gradlew exercises --tests "*ProfileLimitRaceTest"
```

```
zaman   istek A                 istek B
  1     say -> 4
  2                             say -> 4
  3     ekle, COMMIT
  4                             ekle, COMMIT      <- 6. profil
```

## Sorular
1. Kritik bölge hangi satırda başlar, ne zaman biter: metot dönünce mi, commit olunca mı?
2. `create` zaten `@Transactional`. Neden yetmiyor? PostgreSQL'in varsayılan izolasyon seviyesinde B, A'nın commit edilmemiş satırını görür mü?
3. `VerifyEmail` alıştırmasında kilitlenecek belli bir satır vardı. Burada korunması gereken satır henüz yok. O zaman iki istek hangi ortak şeyde buluşabilir?
4. `account` tablosu identity modülünün. Oradaki satırı kilitlemek hangi kuralı çiğner?
5. Kilit yerine kuralı veritabanına bıraksan hangi kısıt "en fazla 5" anlamına gelirdi? Yeni bir sütun ister mi?
6. Uygulama iki instance olarak çalışırsa çözümün hâlâ geçerli mi?
7. Çözümün iki farklı hesabı birbirini bekletir mi? Bekletmemeli.
8. Kaybeden istekler 500 değil 409 `profile_limit_reached` almalı. Çözümünde bu nerede sağlanıyor?

Şema değişikliği gerekirse `V18`i değiştirme, yeni migration ekle.

## Bitince
- `ProfileLimitRaceTest` içindeki `@Tag("exercise")` satırını ve `CreateProfile` içindeki `TODO race condition` satırını sil.
- `./gradlew check` yeşil olmalı.

## Sonuçlarım

(Çözdükten sonra buraya kendi cümlelerinle yaz.)
