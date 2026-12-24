# API

Güncel sözleşme uygulama çalışırken `/api-docs` adresindedir. Hatalar RFC 9457 Problem Details biçimindedir.

`/api/**` istekleri `Accept-Language` başlığını okur: `tr`, `en`, `fr`; diğerleri ve boş başlık `en`. Yanıtlar `Content-Language` ve `Vary: Accept-Language` taşır. `/catalog/featured` ve `/catalog/rows` istenen dilde döner ([ADR 0008](../decisions/0008-content-language.md)).

| Uç nokta | Döner |
|---|---|
| `GET /api/v1/catalog/featured` | Öne çıkan içerik. Önce film, yoksa dizi; ikisi de yoksa 404 |
| `GET /api/v1/catalog/rows` | Ana sayfa sıraları ve kartları, `position` sırasıyla |

## Bilinen eksik
`/catalog/rows` tüm sıraları tek seferde döner. Proje kuralı listelerde cursor sayfalama ister; adım 5 tamamlanmadan eklenecek.
