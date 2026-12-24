# 0008: İçerik dili ve çeviri tabloları

## Durum
Kabul edildi (2026-12-24)

## Bağlam
Katalog metinleri veritabanında yalnızca Türkçe. Arayüz tr, en ve fr destekliyor; içerik de aynı dillerde görünmeli.

## Seçenekler
- Her dil için ek sütun (`name_en`, `name_fr`): basit, ama her yeni dil şema değişikliği ister.
- Tüm metinleri çeviri tablolarına taşımak: tek kaynak, ama mevcut veriyi taşıyan bir migration gerekir.
- Mevcut sütunlar Türkçe asıl metin kalır, `en` ve `fr` çeviri tablolarına yazılır: veri taşınmaz.

## Karar
Üçüncü seçenek. Dil `Accept-Language` başlığından okunur (`tr`, `en`, `fr`); desteklenmeyen veya belirtilmeyen dil `en` sayılır. Çevirisi olmayan kayıtta Türkçe asıl metin döner. API yanıtları `Content-Language` ve `Vary: Accept-Language` taşır. Yanıtın biçimi değişmez.

Gerçek yapım adları (ör. Sintel) çevrilmez, uydurma yer tutucu adlar çevrilir.

## Sonuçlar
- Türkçe metin ile çeviriler farklı yerlerde durur.
- Yeni dil için yeni sütun veya tablo gerekmez; `locale` kontrol kısıtı (V7, V8) yeni bir migration ile genişletilir, `RequestLanguageConfiguration.SUPPORTED` listesine dil eklenir ve çeviri satırları yazılır.
- Sorgular çeviri tablolarına da bakar.
- Hata mesajlarının çevirisi bu adımda yok.
