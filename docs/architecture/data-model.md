# Veri modeli

Şema Flyway'e aittir (`src/main/resources/db/migration`). `catalog`, `identity` ve `profile` modüllerinin tabloları var.

| Tablo | İçerik |
|---|---|
| `movie` | Film: ad, açıklama, telif atfı, tür (`genre_id`), yıl, yaş sınırı, görsel (`image_url`, `image_credit`), önizleme videosu (`preview_url`, `preview_credit`), `featured`, `top10`, `badge` |
| `series` | Dizi: `movie` ile aynı sütunlar. Sezon sayısı `season` satırlarından hesaplanır |
| `genre`, `genre_translation` | Tür adı ve `en`, `fr` çevirisi. İçerik başına tek tür ([ADR 0015](../decisions/0015-genres-seasons-and-episodes.md)) |
| `season` | Dizinin sezonu. Numara dizi içinde tektir |
| `episode`, `episode_translation` | Bölüm: numara (sezon içinde tek), ad, açıklama, saniye olarak süre; ad ve açıklamanın çevirisi |
| `movie_translation`, `series_translation` | Ad ve açıklamanın `en` ve `fr` çevirisi. Boş alan Türkçe asıl metni kullanır ([ADR 0008](../decisions/0008-content-language.md)) |
| `home_row` | Ana sayfa sırası: başlık, `position`, `layout` |
| `home_row_translation`, `home_row_item_translation` | Sıra başlığı ve bölüm adının `en` ve `fr` çevirisi |
| `home_row_item` | Sıradaki kart: `movie_id` veya `series_id`. Veritabanı tam olarak birinin dolu olmasını zorunlu kılar |
| `account` | Hesap. `email_verified_at` boşsa e-posta doğrulanmamıştır |
| `email_verification` | Hesabın açık doğrulama kodu: özet, yanlış deneme sayısı, bitiş |
| `password_reset_token` | Sıfırlama bağlantılarının token özeti, bitiş, kullanım zamanı |
| `device`, `refresh_token` | Oturum açılan cihazlar ve refresh token özetleri |
| `profile` | Hesabın profilleri. `account_id` bilerek foreign key değildir ([ADR 0014](../decisions/0014-profiles.md)) |

Film ve dizi ayrı tablolardır ([ADR 0006](../decisions/0006-separate-movie-and-series.md)). Sıra ikisini karıştırabildiği için `home_row_item` iki ayrı yabancı anahtar taşır.

## Görseller
`image_url` göreli yoldur: `/images/catalog-images/<dosya>.webp`. Dosya MinIO'dadır, sunucu adresi veritabanına yazılmaz. `image_credit` yalnızca lisans atıf istiyorsa doludur ([ADR 0012](../decisions/0012-catalog-images.md)). Yeni başlık eklenirken `scripts/catalog-images/manifest.json` dosyasına da eklenir.

`preview_url` kartın üzerinde oynayan kısa videodur ve çoğu başlıkta boştur ([ADR 0013](../decisions/0013-catalog-previews.md)). Dosyaları `scripts/catalog-images/previews.json` listeler.

## Geçici alanlar
- `home_row_item.progress_percent`: gerçek ilerleme `playback` modülünden gelecek.
- `home_row_item.episode_title`, `duration_minutes`: hâlâ kartın kendi verisi. `episode` tablosu var, ama yer tutucu dizilerin bölümü olmadığı için kartlar ona bağlı değil.
- "Listem" sabit bir sıradır; profil gelince profile ait olacak.
- `V2`, `V4`, `V5`, `V6` örnek veri, `V9` bunların `en` ve `fr` çevirilerini ekler. `Örnek içerik` atıflı başlıkların hepsi uydurmadır.
