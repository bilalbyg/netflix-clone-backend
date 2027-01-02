# API

Güncel sözleşme uygulama çalışırken `/api-docs` adresindedir. Hatalar RFC 9457 Problem Details biçimindedir.

`/api/**` istekleri `Accept-Language` başlığını okur: `tr`, `en`, `fr`; diğerleri ve boş başlık `en`. Yanıtlar `Content-Language` ve `Vary: Accept-Language` taşır. `/catalog/featured` ve `/catalog/rows` istenen dilde döner ([ADR 0008](../decisions/0008-content-language.md)).

| Uç nokta | Döner |
|---|---|
| `GET /api/v1/catalog/featured` | Öne çıkan içerik. Önce film, yoksa dizi; ikisi de yoksa 404 |
| `GET /api/v1/catalog/rows` | Ana sayfa sıraları ve kartları, `position` sırasıyla, sayfalı: `items` ve `nextCursor`. `limit` 1-50, varsayılan 10 |
| `GET /api/v1/catalog/movies`, `/catalog/series` | Sayfalı liste, en yeni önce: `items` ve `nextCursor`. `limit` 1-50, varsayılan 20 |
| `GET /api/v1/catalog/movies/{id}` | Film detayı ve telif atfı (`attribution`, `attributionUrl`); yoksa 404 `content_not_found` |
| `GET /api/v1/catalog/series/{id}` | Dizi detayı, telif atfı, sezonlar ve bölümler; yoksa 404 `content_not_found` |
| `POST /api/v1/auth/refresh` | Yeni erişim token'ı ve yeni refresh token; geçersizse 401 |
| `POST /api/v1/auth/logout` | Her zaman 204. Yalnızca bu cihazın oturumunu kapatır |
| `GET /api/v1/catalog/trending` | Ziyaretçiye açık Top 10 sırası |
| `POST /api/v1/auth/password/forgot` | Her zaman 204; hesap varsa sıfırlama bağlantısı gönderir |
| `POST /api/v1/auth/password/reset` | Bağlantıdaki token ile yeni parola; 204 veya 400 `invalid_reset_token` |
| `GET /api/v1/me` | Oturumdaki hesap: `id`, `email`, `emailVerified` |
| `POST /api/v1/me/email-verification` | 6 haneli kodu doğrular; 400 `wrong_verification_code` veya `verification_code_expired` |
| `POST /api/v1/me/email-verification/code` | Yeni kod gönderir, eskisi geçersiz olur; zaten doğrulanmışsa 409 `email_already_verified` |
| `POST /api/v1/me/password` | Parolayı değiştirir, diğer cihazların oturumunu ve açık sıfırlama bağlantılarını kapatır; 400 `wrong_password` |
| `DELETE /api/v1/me/sessions` | Bütün cihazların oturumunu kapatır |
| `GET /api/v1/profiles` | Hesabın profilleri, oluşturulma sırasıyla: `id`, `name`, `isKids`, `avatar`. En fazla 5, sayfalama yok |
| `POST /api/v1/profiles` | Profil oluşturur, 201. `name` 1-50 karakter, `avatar`: `CLASSIC`, `KIDS`, `BLUE`, `GREEN`, `YELLOW`. 5 profil varsa 409 `profile_limit_reached` ([ADR 0014](../decisions/0014-profiles.md)) |

## Sayfalama
Sonraki sayfa için yanıttaki `nextCursor` değeri `cursor` parametresiyle aynen geri gönderilir. `nextCursor` boşsa son sayfadır. Bozuk cursor 400 `invalid_cursor` alır ([ADR 0016](../decisions/0016-cursor-pagination.md)).

## Kim neye erişir
Erişim token'ı `Authorization: Bearer ...` başlığıyla gelir ([ADR 0009](../decisions/0009-tokens-and-passwords.md)).

| Yol | Gereken |
|---|---|
| `/auth/**`, `/catalog/trending` | Hiçbir şey |
| `/me/**` | Geçerli token, yoksa 401 `not_signed_in` |
| Diğer bütün `/api/**` | Doğrulanmış e-posta, yoksa 403 `email_not_verified` |

## E-posta doğrulama
- Kayıt oturum açar ve 6 haneli kod gönderir (15 dakika, kod başına 5 yanlış deneme).
- Doğrulanmamış hesap giriş yapınca çalışan bir kodu yoksa yenisi gönderilir (saatlik mail sınırı içinde).
- Doğrulamadan sonra istemci `/auth/refresh` çağırır; eski erişim token'ı hâlâ "doğrulanmadı" der.
- Parola sıfırlama bağlantısı da e-postayı doğrulanmış sayar, çünkü yalnızca posta kutusunun sahibinde vardır.

## Oturumu yenileme
- Refresh token bir kez çalışır: her yenileme yenisini verir (7 gün) ve eskisini kullanılmış olarak işaretler (`used_at`).
- Kullanılmış bir token yeniden gelirse çalınmış sayılır ve o cihazın oturumu tümüyle kapanır.
- İstisna, yanıtı kaybolan istek: token en çok 20 saniye önce kullanıldıysa (`identity.refresh-token-grace-period`) ve yerine verilen token hiç kullanılmadıysa yeni bir token verilir. Kullanılmamış olan geçersiz olur; cihazda her zaman en çok bir geçerli token vardır. Geçersiz kılınan token sonradan gelirse oturum kapanır.
- Eksik, bilinmeyen, süresi dolmuş veya kullanılmış token aynı yanıtı alır: 401, `invalid_refresh_token`. Web'de cookie de silinir.
- Giriş, yenileme ve çıkış önce cihaz satırını kilitler; aynı cihazda sırayla çalışırlar.

## Kayıt ve giriş
- Hesap ve ilk oturum tek transaction'da oluşur; oturum açılamazsa hesap da kalmaz.
- İstekle gelen `refresh_token` cookie'si başka bir cihaz kaydına aitse (örneğin aynı tarayıcıda başka hesap) o oturum da kapanır. Başarısız giriş veya kayıt hiçbir oturumu kapatmaz.

## Deneme sınırları
Aşılınca yanıt 429, `too_many_attempts`. Sayaçlar bellekte durur, yeniden başlatınca sıfırlanır. Ayarlar `identity.limits.*` altındadır.

| Sınır | Varsayılan |
|---|---|
| Giriş, istemci adresi ve e-posta birlikte | 15 dakikada 5; başarılı giriş ve parola sıfırlama sayacı temizler |
| Giriş, istemci adresi (tüm e-postalar) | 15 dakikada 50; başarılı giriş de sayılır ve sıfırlamaz |
| Giriş, e-posta (tüm adresler) | 15 dakikada 100; başarılı giriş de sayılır ve sıfırlamaz |
| Kayıt, istemci adresi | saatte 10 |
| Parola değiştirme, hesap | 15 dakikada 5 |
| Yeni doğrulama kodu, hesap | saatte 5 |
| Sıfırlama maili | saatte: adres ve e-posta birlikte 3, adres 20, e-posta 10 |

İstemci adresi bağlantının adresidir (`getRemoteAddr`). `X-Forwarded-For` herkes tarafından yazılabildiği için okunmaz (`server.forward-headers-strategy: none`). Bu yüzden bir proxy arkasında, Vite geliştirme proxy'si dahil, güvenilir proxy ayarlanana kadar bütün istemciler tek adres sayılır ve sınırları paylaşır.

## Oturumu kapatma
- Web refresh token'ı `refresh_token` cookie'siyle, mobil isteğe bağlı gövdeyle gönderir: `{"refreshToken": "..."}`. İkisi de varsa cookie kullanılır.
- Token kullanılmış olsa bile cihazın bütün refresh token'ları silinir.
- Token yoksa veya bilinmiyorsa da yanıt 204'tür. Cookie her durumda silinir (`Max-Age=0`).
- Erişim token'ı iptal edilmez, süresi dolana kadar (en çok 15 dakika) geçerlidir.
