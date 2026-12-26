# 0013: Kart önizleme videoları hazır küçük dosyalar

## Durum
Kabul edildi (2026-12-27)

## Bağlam
Fare bir kartın üzerinde durunca kısa bir video oynamalı. 71 başlığın 67'si kurgusal, fragmanı yok. HLS ve FFmpeg işi 6. adımda (`media`) yapılacak.

## Seçenekler
- 6. adımı beklemek: tek video yolu olur, ama önizleme gecikir.
- Her başlığa stok video bulmak: hepsi hareketli olur, 67 videonun lisansı ve içeriği tek tek incelenir.
- Gerçek filmlere kendi videosunu vermek, diğerlerinde kapak görselini sabit göstermek.

## Karar
- Üçüncü seçenek. `preview_url` boşsa istemci kapak görselini kullanır. Görseli yavaşça hareket ettirmek denendi, videoymuş gibi durduğu için kaldırıldı.
- Dosyalar kaynakta hazır bulunan 480p WebM veya MP4 sürümleridir (3-11 MB), dönüştürülmeden yüklenir. Tarayıcı bunları parça parça ister, HLS gerekmez.
- `previews.json` ayrı bir manifesttir ve [ADR 0012](0012-catalog-images.md)'deki script yükler. `catalog-previews` bucket'ı da yalnızca adı bilinen dosyayı okutur.
- Videonun yazarı kapak görselininkinden farklı olabildiği için atıfı ayrı sütundadır: `preview_credit`.

## Sonuçlar
- Kurgusal başlıklara ileride, eklenen videolardan kesilen kısa kesitler konabilir; `preview_url` doldurmak yeter.
- Tears of Steel'de küçük resmi fragman olmadığı için filmden bir dakikalık klip, Caminandes'te ilk bölümün tamamı oynar.
- Bağlantı hızına göre kalite seçilmez. 6. adımda HLS gelince önizleme ona taşınabilir.
- Manifest ile veritabanı `CatalogPreviewsTest` ile karşılaştırılır.
