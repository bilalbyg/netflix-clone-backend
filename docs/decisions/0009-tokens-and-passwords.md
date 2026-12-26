# 0009: Token'lar, parolalar ve istek koruması

## Durum
Kabul edildi (2026-12-26)

## Bağlam
Web ve mobil aynı API'yi kullanacak. Backend her istekte kullanıcıyı tanımalı ve oturumu cihaz bazında kapatabilmeli.

## Seçenekler
- Sunucu oturumu (cookie): basit, ama her istekte ortak bir oturum deposu ister ve mobile uymaz.
- Yalnızca uzun ömürlü JWT: basit, ama çalınırsa iptal edilemez.
- Kısa ömürlü JWT ve veritabanında refresh token: istekler veritabanına sormadan doğrulanır, oturum yine kapatılabilir.

## Karar
- Erişim token'ı: 15 dakikalık JWT, HS256 (tek servis imzalayıp doğruluyor). Spring Security Resource Server doğrular.
- Refresh token: 7 gün, rastgele, tek kullanımlık; veritabanında yalnızca SHA-256 özeti durur.
- Kullanılmış refresh token yeniden gelirse çalınmış sayılır ve cihazın oturumu kapanır. Yanıtı kaybolan istek için 20 saniyelik tolerans vardır.
- Parola: BCrypt. En çok 72 bayt okuduğu için daha uzunu reddedilir.
- `/api/**` varsayılan olarak doğrulanmış hesap ister. Açık uçlar `ProtectRequests` içinde tek tek yazılır; unutulan yeni uç kapalı kalır.
- E-posta doğrulaması JWT içindeki `email_verified` alanındadır, katalog isteği veritabanına sormaz.

## Sonuçlar
- Oturum kapatılınca erişim token'ı süresi dolana kadar (en çok 15 dakika) çalışır.
- Kodu doğrulayan istemci token'ını yenilemelidir, eskisi hâlâ "doğrulanmadı" der.
- Servisler ayrılınca (v2 ve sonrası) ortak gizli anahtar yerine açık/özel anahtar çifti gerekir.
