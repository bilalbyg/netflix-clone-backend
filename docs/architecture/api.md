# API

Güncel sözleşme uygulama çalışırken `/api-docs` adresindedir. Hatalar RFC 9457 Problem Details biçimindedir.

`/api/**` istekleri `Accept-Language` başlığını okur: `tr`, `en`, `fr`; diğerleri ve boş başlık `en`. Yanıtlar `Content-Language` ve `Vary: Accept-Language` taşır. `/catalog/featured` ve `/catalog/rows` istenen dilde döner ([ADR 0008](../decisions/0008-content-language.md)).

| Uç nokta | Döner |
|---|---|
| `GET /api/v1/catalog/featured` | Öne çıkan içerik. Önce film, yoksa dizi; ikisi de yoksa 404 |
| `GET /api/v1/catalog/rows` | Ana sayfa sıraları ve kartları, `position` sırasıyla |
| `POST /api/v1/auth/refresh` | Yeni erişim token'ı ve yeni refresh token; geçersizse 401 |
| `POST /api/v1/auth/logout` | Her zaman 204. Yalnızca bu cihazın oturumunu kapatır |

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
| Giriş, istemci adresi ve e-posta birlikte | 15 dakikada 5; başarılı giriş sıfırlar |
| Giriş, istemci adresi (tüm e-postalar) | 15 dakikada 50; başarılı giriş de sayılır ve sıfırlamaz |
| Giriş, e-posta (tüm adresler) | 15 dakikada 100; başarılı giriş de sayılır ve sıfırlamaz |
| Kayıt, istemci adresi | saatte 10 |

İstemci adresi bağlantının adresidir (`getRemoteAddr`). `X-Forwarded-For` herkes tarafından yazılabildiği için okunmaz (`server.forward-headers-strategy: none`). Bu yüzden bir proxy arkasında, Vite geliştirme proxy'si dahil, güvenilir proxy ayarlanana kadar bütün istemciler tek adres sayılır ve sınırları paylaşır.

## Oturumu kapatma
- Web refresh token'ı `refresh_token` cookie'siyle, mobil isteğe bağlı gövdeyle gönderir: `{"refreshToken": "..."}`. İkisi de varsa cookie kullanılır.
- Token kullanılmış olsa bile cihazın bütün refresh token'ları silinir.
- Token yoksa veya bilinmiyorsa da yanıt 204'tür. Cookie her durumda silinir (`Max-Age=0`).
- Erişim token'ı iptal edilmez, süresi dolana kadar (en çok 15 dakika) geçerlidir.

## Bilinen eksik
`/catalog/rows` tüm sıraları tek seferde döner. Proje kuralı listelerde cursor sayfalama ister; adım 5 tamamlanmadan eklenecek.
