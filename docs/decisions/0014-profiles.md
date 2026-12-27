# 0014: Profiller hesaba yalnızca kimlikle bağlı

## Durum
Kabul edildi (2026-12-27)

## Bağlam
Bir hesabın en fazla 5 profili olur. `profile` modülü hesabın kim olduğunu bilmeli, ama `account` tablosu `identity` modülünündür. İlk profilin nasıl oluşacağı da belli olmalı.

## Seçenekler
**Hesaba bağ**
- Foreign key: veritabanı tutarlılığı korur, hesap silinince profiller de silinir. Ama iki modülün tabloları birbirine bağlanır ve v3'te ayrı veritabanlarına bölünemez.
- Yalnızca kimlik: modüller tabloda da ayrı kalır. Tutarlılık uygulamanın işi olur.

**İlk profil**
- Kullanıcı oluşturur: ek kod yok, eski hesaplarda da çalışır. Bir ekran fazladır.
- E-posta doğrulanınca olayla oluşur: akış kısadır, ama eski hesaplar için ayrıca iş gerekir.

## Karar
- `profile.account_id` foreign key taşımaz.
- Hesap kimliği `identity` modülünün public tipi `SignedInAccount` ile token'dan okunur.
- İlk profili kullanıcı oluşturur; yeni hesabın listesi boştur.
- `GET /api/v1/profiles` sayfalama yapmaz: liste en fazla 5 öğedir. Listelerde cursor kuralının bilinçli istisnası.
- `avatar` bir görsel adresi değil, sabit bir addır. Her istemci kendi çizer.

## Sonuçlar
- Hesap silme özelliği gelince profiller bir olayla silinmeli, yoksa sahipsiz kalırlar.
- Düzenleme ve silme henüz yok: 5 profili dolan hesap yer açamaz.
- `POST` tekrar anahtarı (idempotency key) almaz. Yanıtı kaybolan istek yeniden gönderilirse ikinci profil oluşur; web bunu kullanıcıya söyler (frontend ADR 0005).
- Sınır aynı anda gelen isteklerde aşılabiliyor; açık alıştırma: [profile-limit-race.md](../learning/profile-limit-race.md).
