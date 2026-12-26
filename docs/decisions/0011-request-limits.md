# 0011: Deneme sınırları uygulama belleğinde

## Durum
Kabul edildi (2026-12-26)

## Bağlam
Sınır olmadan parola denenebilir, sınırsız hesap açılabilir ve birinin posta kutusu maille doldurulabilir. BCrypt bilerek yavaş olduğu için bu istekler sunucuyu da yorar.

## Seçenekler
- Bellekte sayaç: ek altyapı yok, hızlı. Yeniden başlatınca sıfırlanır, birden fazla instance arasında paylaşılmaz.
- PostgreSQL'de sayaç: kalıcı ve ortak, ama her deneme veritabanına yazar.
- Redis: bu iş için uygun araç, ama v1'de Redis yok ve yalnızca bunun için eklenmez.
- Bucket4j gibi bir kütüphane: hazır, ama kilit ve kritik bölge konusu bu projede öğrenme hedefi.

## Karar
- `LoginAttempts` bir anahtarın sabit zaman penceresindeki denemelerini sayar; oku, karar ver, yaz tek kilit içindedir.
- `RequestLimits` hangi sınırların olduğunu bilir: IP, e-posta, ikisi birlikte veya hesap.
- Yalnızca e-postaya göre düşük sınır konmaz, yoksa bir yabancı hesabın sahibini kolayca kilitler.
- `X-Forwarded-For` okunmaz, çünkü isteyen uydurabilir.

Değerler: [api.md](../architecture/api.md).

## Sonuçlar
- İki instance çalışırsa sınırlar iki katına çıkar. v2'de Redis gelince taşınacak.
- Proxy arkasında güvenilir proxy ayarı yapılana kadar herkes aynı IP'den geliyor görünür.
