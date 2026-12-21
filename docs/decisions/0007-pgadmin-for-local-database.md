# 0007: Yerel veritabanı için pgAdmin

## Durum
Kabul edildi (2026-12-21)

## Bağlam
Tabloları ve verileri görsel olarak incelemek istiyoruz.

## Seçenekler
- `psql`: ek kurulum istemez, ama görsel değil.
- IDE'nin veritabanı aracı: kişiye ve IDE sürümüne bağlı.
- `docker-compose.yml` içinde pgAdmin: herkes aynı ortamı tek komutla alır.

## Karar
pgAdmin, yalnızca yerel geliştirme için. Girişsiz çalıştığı için port yalnızca `127.0.0.1` üzerinde açık. Bağlantı `docker/pgadmin/servers.json` ile hazır gelir.

## Sonuçlar
- Bir konteyner ve bir volume daha.
- Bu ayarlar üretim ortamında kullanılamaz.
