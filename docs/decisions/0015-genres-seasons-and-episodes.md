# 0015: Tür, sezon ve bölüm kendi tablolarında

## Durum
Kabul edildi (2026-12-27)

## Bağlam
Tür her film ve dizide düz metindi, çevirisi de her başlıkta tekrar ediyordu: "Animasyon" için 28 çeviri satırı vardı. Dizinin yalnızca sezon sayısı tutuluyordu, bölümler yoktu.

## Seçenekler
**Tür**
- Metin olarak kalması: iş yok, ama çeviriler tekrar eder ve aynı tür iki farklı yazılabilir.
- `genre` tablosu, içerik başına tek tür: tekrar biter, API'deki `genre` alanı değişmez.
- `genre` tablosu, içerik başına birden çok tür: gerçeğe daha yakın, ama API ve web birlikte değişmeli.

**Sezon sayısı**
- `season_count` sütunu kalır: sorgu basit, ama sezon tablosuyla çelişebilir.
- Sezonlardan sayılır: tek doğruluk kaynağı, dizi başına küçük bir alt sorgu.

## Karar
- `genre` tablosu, şimdilik içerik başına tek tür. Birden çok tür sonraki iş olarak planlandı.
- `season_count` kaldırıldı, sayı `season` satırlarından hesaplanır (`@Formula`).
- Aynı dizide sezon numarası, aynı sezonda bölüm numarası tekrar edemez. Kuralı veritabanı korur.
- Bölüm süresi saniyedir: Llama Drama 90 saniyedir, dakikaya yuvarlamak bilgi kaybettirir. Biçimleme istemcinin işidir.

## Sonuçlar
- Yer tutucu dizilerin sezonları var, bölümleri yok. Gerçek bölümler yalnızca Caminandes'te.
- Birden çok türe geçmek için ara tablo ve veri taşıma gerekir, `genre` tablosu aynı kalır.
- `V19` eski sütunları siler; önceki sürüm bu veritabanıyla çalışmaz.
