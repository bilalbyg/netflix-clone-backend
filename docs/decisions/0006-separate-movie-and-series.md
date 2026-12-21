# 0006: Film ve dizi ayrı entity

## Durum
Kabul edildi (2026-12-21)

## Bağlam
Banner film veya dizi gösterebilmeli. Dizilere ileride sezon ve bölüm eklenecek, filmlerde bunlar yok.

## Seçenekler
- Tek tablo ve `type` sütunu: listeleme ve "tek öne çıkan içerik" kuralı kolay, ama sezon gibi ilişkiler yanlış türe de bağlanabilir.
- Ayrı `movie` ve `series` tabloları: her tür kendi alanlarıyla büyür.

## Karar
Ayrı tablolar. Ortak alanlar tablosu olmayan `@MappedSuperclass` içinde.

## Sonuçlar
- İki türü birlikte listelemek iki sorgu ister.
- "Öne çıkan tek içerik" veritabanında zorlanamaz. Önce film, yoksa dizi döner.
