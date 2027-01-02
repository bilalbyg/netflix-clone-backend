# 0016: Cursor ile sayfalama

## Durum
Kabul edildi (2026-12-27)

## Bağlam
Film ve dizi listeleri sayfa sayfa okunur. Kullanıcı kaydırırken araya yeni içerik eklenebilir. Örnek veride birçok başlığın `created_at` değeri aynıdır.

## Seçenekler
- `OFFSET`: basit, istenen sayfaya atlanabilir. Araya kayıt girince öğe tekrarlanır veya atlanır; ileri sayfalarda veritabanı atladığı satırları da okur.
- Cursor (keyset): son öğeden devam eder, kaymaz ve index ile hızlı kalır. Belirli bir sayfaya atlanamaz.
- Spring Data `Window` ve `KeysetScrollPosition`: aynı sorguyu hazır üretir, ama cursor'ı metne çevirmek yine bize kalır ve sorgu görünmez olur.

## Karar
- Cursor, sorgu elle yazılır. Sıra `created_at desc, id desc`; eşit zamanlarda `id` karar verir.
- Cursor, son öğenin iki değerinin Base64 halidir. İstemci içini okumaz, aynen geri gönderir. İmzalı değildir: gizli bilgi taşımaz.
- Bir fazla kayıt okunur; gelirse sonraki sayfa vardır. Ayrı `count` sorgusu yok.
- `limit` 1-50, varsayılan 20. Bozuk cursor 400 `invalid_cursor` alır, sessizce ilk sayfaya dönülmez.

- `/catalog/rows` aynı yöntemi kullanır, cursor'ı yalnızca `position` değeridir: bu değer iki sırada aynı olamaz. Varsayılan `limit` 10.

## Sonuçlar
- `/catalog/rows` yanıtı düz listeden `items` ve `nextCursor` biçimine geçti. Geriye uyumsuzdur, web aynı anda değişti; başka istemci yoktu.
- Toplam sayı ve sayfa numarası yok; sonsuz kaydırma için gerekmez.
- Kaydırma sırasında eklenen içerik, liste baştan okununca görünür.
- `V20` iki tabloya bu sıraya uygun index ekler.
