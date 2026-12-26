# 0010: E-posta gönderimi ve doğrulama kodu

## Durum
Kabul edildi (2026-12-26)

## Bağlam
Hesabın e-postası gerçekten kullanıcının mı bilinmiyor ve parolasını unutan kullanıcı geri dönemiyor. İkisi de mail gerektirir.

## Seçenekler
- Gönderim: sağlayıcının kendi API'si (SendGrid, SES) veya SMTP. SMTP her sağlayıcıyla ve yerel test sunucusuyla çalışır.
- Doğrulama: bağlantı veya kod. Kod, kaydın yapıldığı ekranda kalmayı sağlar ve mobilde de aynıdır.
- Gönderme anı: istek içinde, commit sonrası, ya da veritabanında bekleyen mail kuyruğu (outbox).

## Karar
- `spring-boot-starter-mail` ile SMTP. Yerelde Mailpit yakalar; gerçek gönderim `.env` ile açılır.
- 6 haneli kod, 15 dakika, kod başına 5 yanlış deneme. Parola sıfırlama için rastgele token, 30 dakika, tek kullanım.
- Mail commit'ten sonra ayrı thread'de gider: geri alınan kayıt mail göndermez, yavaş mail sunucusu veritabanı bağlantısını tutmaz.
- `account.email_verified_at` boşsa hesap doğrulanmamıştır.

## Sonuçlar
- Kısa kesintide gönderim iki kez daha denenir. Yine olmazsa yalnızca loga yazılır, kullanıcı yeni kod ister. Outbox v2'de mesajlaşmayla birlikte düşünülecek.
- Kodun özeti veritabanında durur, ama 1.000.000 olasılık hızla denenebilir. Veritabanını okuyan biri açık kodları bulabilir; koruma kısa süredir.
