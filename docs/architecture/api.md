# API

Güncel sözleşme uygulama çalışırken `/api-docs` adresindedir. Hatalar RFC 9457 Problem Details biçimindedir.

| Uç nokta | Döner |
|---|---|
| `GET /api/v1/catalog/featured` | Öne çıkan içerik. Önce film, yoksa dizi; ikisi de yoksa 404 |
| `GET /api/v1/catalog/rows` | Ana sayfa sıraları ve kartları, `position` sırasıyla |

## Bilinen eksik
`/catalog/rows` tüm sıraları tek seferde döner. Proje kuralı listelerde cursor sayfalama ister; adım 5 tamamlanmadan eklenecek.
