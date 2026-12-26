-- Pictures live in MinIO, loaded by scripts/load-catalog-images.sh. Sources and licenses: scripts/catalog-images/manifest.json.
-- image_credit is filled only when the license asks for a visible credit.
alter table movie
    add column image_credit varchar(300);

alter table series
    add column image_credit varchar(300);

update movie
set image_url = '/images/catalog-images/' || image.file
from (values
    ('Babamın Saati', 'babamin-saati.webp'),
    ('Big Buck Bunny', 'big-buck-bunny.webp'),
    ('Buzul Çağrısı', 'buzul-cagrisi.webp'),
    ('Cam Şehir', 'cam-sehir.webp'),
    ('Cesur Kirpi', 'cesur-kirpi.webp'),
    ('Davetsiz Misafir', 'davetsiz-misafir.webp'),
    ('Denizaltı Kedisi', 'denizalti-kedisi.webp'),
    ('Eski Fotoğraf', 'eski-fotograf.webp'),
    ('Gece Vardiyası', 'gece-vardiyasi.webp'),
    ('Huysuz Komşu', 'huysuz-komsu.webp'),
    ('Kayıp Balon', 'kayip-balon.webp'),
    ('Kayıp Harita', 'kayip-harita.webp'),
    ('Komik Miras', 'komik-miras.webp'),
    ('Kum Denizi', 'kum-denizi.webp'),
    ('Kırık Pusula', 'kirik-pusula.webp'),
    ('Liman İşleri', 'liman-isleri.webp'),
    ('Mektuplar', 'mektuplar.webp'),
    ('Müdür Kayıp', 'mudur-kayip.webp'),
    ('Neon Dedektif', 'neon-dedektif.webp'),
    ('Sessiz Bodrum', 'sessiz-bodrum.webp'),
    ('Sintel', 'sintel.webp'),
    ('Sisli Göl', 'sisli-gol.webp'),
    ('Son Kat', 'son-kat.webp'),
    ('Son Tren', 'son-tren.webp'),
    ('Sonradan Anlarsın', 'sonradan-anlarsin.webp'),
    ('Tatil Kazası', 'tatil-kazasi.webp'),
    ('Tatlı Telaş', 'tatli-telas.webp'),
    ('Tears of Steel', 'tears-of-steel.webp'),
    ('Ters Köşe', 'ters-kose.webp'),
    ('Uzak Liman', 'uzak-liman.webp'),
    ('Yanlış Düğün', 'yanlis-dugun.webp'),
    ('Yaz Planı', 'yaz-plani.webp'),
    ('Yeni Çırak', 'yeni-cirak.webp'),
    ('Yıldız Tozu', 'yildiz-tozu.webp')
) as image (name, file)
where movie.name = image.name;

update series
set image_url = '/images/catalog-images/' || image.file
from (values
    ('Ay Tavşanı', 'ay-tavsani.webp'),
    ('Aşk Adası Kuzey', 'ask-adasi-kuzey.webp'),
    ('Bahçeli Ev', 'bahceli-ev.webp'),
    ('Bulut Gezginleri', 'bulut-gezginleri.webp'),
    ('Büyücü Okulu 9', 'buyucu-okulu-9.webp'),
    ('Büyük Yarışma', 'buyuk-yarisma.webp'),
    ('Caminandes', 'caminandes.webp'),
    ('Derin Mavi', 'derin-mavi.webp'),
    ('Dosya 41', 'dosya-41.webp'),
    ('Ece Lizbon’da', 'ece-lizbon-da.webp'),
    ('Ejder Vadisi', 'ejder-vadisi.webp'),
    ('Ev Baştan', 'ev-bastan.webp'),
    ('Gece Kanatları', 'gece-kanatlari.webp'),
    ('Gizem Kulübü', 'gizem-kulubu.webp'),
    ('Kahve Molası', 'kahve-molasi.webp'),
    ('Kasaba', 'kasaba.webp'),
    ('Kilitli Köşk', 'kilitli-kosk.webp'),
    ('Komşu Daire', 'komsu-daire.webp'),
    ('Kuzey Işıkları', 'kuzey-isiklari.webp'),
    ('Körfez Cinayetleri', 'korfez-cinayetleri.webp'),
    ('Küçük Kâşifler', 'kucuk-kasifler.webp'),
    ('Mahalle Fırını', 'mahalle-firini.webp'),
    ('Mantar Ormanı', 'mantar-ormani.webp'),
    ('Mutfak Düellosu', 'mutfak-duellosu.webp'),
    ('Ofis Halleri', 'ofis-halleri.webp'),
    ('Perili Fener', 'perili-fener.webp'),
    ('Robot Komşum', 'robot-komsum.webp'),
    ('Saray Sokağı', 'saray-sokagi.webp'),
    ('Siyah Kıyı', 'siyah-kiyi.webp'),
    ('Sorgu Odası', 'sorgu-odasi.webp'),
    ('Staj Günlüğü', 'staj-gunlugu.webp'),
    ('Tuz ve Rüzgâr', 'tuz-ve-ruzgar.webp'),
    ('Yeni Yüzler', 'yeni-yuzler.webp'),
    ('Yirmi Altı', 'yirmi-alti.webp'),
    ('Zaman Terzisi', 'zaman-terzisi.webp'),
    ('Üç Anahtar', 'uc-anahtar.webp'),
    ('İkinci Şans', 'ikinci-sans.webp')
) as image (name, file)
where series.name = image.name;

update movie set image_credit = '© Blender Foundation, CC BY 3.0' where name in ('Big Buck Bunny', 'Sintel', 'Tears of Steel');
-- The banner shows the attribution, so it has to name the license of the new picture.
update series
set image_credit = '© Blender Foundation, CC BY 3.0',
    attribution = '© Blender Foundation | caminandes.com, CC BY 3.0'
where name = 'Caminandes';
