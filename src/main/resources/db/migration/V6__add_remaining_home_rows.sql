alter table home_row_item
    add column episode_title    varchar(200),
    add column duration_minutes integer,
    add column progress_percent integer check (progress_percent between 0 and 100);

-- Placeholder titles: none of them is a real production.
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Bulut Gezginleri', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Animasyon', 2017, 'Genel', false, null, 6);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Robot Komşum', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Animasyon', 2012, 'Genel', true, null, 1);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Mantar Ormanı', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Animasyon', 2017, 'Genel', false, null, 2);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Küçük Kâşifler', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Animasyon', 2012, 'Genel', false, null, 1);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Ay Tavşanı', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Animasyon', 2015, 'Genel', false, null, 1);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Kayıp Balon', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Animasyon', 2025, 'Genel', false, null);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Denizaltı Kedisi', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Animasyon', 2022, 'Genel', false, null);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Cesur Kirpi', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Animasyon', 2021, 'Genel', false, null);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Yıldız Tozu', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Animasyon', 2015, 'Genel', true, null);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Büyücü Okulu 9', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Fantastik', 2018, '16+', false, null, 5);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Ejder Vadisi', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Fantastik', 2020, '16+', false, null, 1);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Perili Fener', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Fantastik', 2017, '13+', false, null, 5);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Zaman Terzisi', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Fantastik', 2021, '7+', false, 'LAST_CHANCE', 5);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Yanlış Düğün', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Komedi', 2024, '18+', false, 'NEW');
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Tatil Kazası', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Komedi', 2017, '18+', false, null);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Müdür Kayıp', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Komedi', 2013, '13+', false, null);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Komik Miras', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Komedi', 2026, '18+', false, null);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Davetsiz Misafir', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Komedi', 2021, '16+', false, null);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Ofis Halleri', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Komedi', 2014, '18+', false, null, 4);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Mahalle Fırını', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Komedi', 2012, '18+', false, null, 5);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Staj Günlüğü', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Komedi', 2017, '16+', false, 'NEW', 4);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Sessiz Bodrum', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Korku', 2013, '18+', false, null);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Gece Vardiyası', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Korku', 2023, '18+', false, null);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Sisli Göl', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Korku', 2022, '16+', false, 'LAST_CHANCE');
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Eski Fotoğraf', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Korku', 2016, '18+', false, 'LAST_CHANCE');
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Son Kat', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Korku', 2012, '16+', false, null);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Mutfak Düellosu', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Reality', 2021, '13+', false, null, 2);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Yeni Yüzler', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Reality', 2014, '16+', false, null, 4);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Ev Baştan', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Reality', 2013, '18+', false, null, 5);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Büyük Yarışma', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Reality', 2026, '16+', false, null, 5);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Aşk Adası Kuzey', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Reality', 2023, '16+', false, null, 6);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Mektuplar', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Drama', 2015, '18+', false, null);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Uzak Liman', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Drama', 2015, '13+', false, null);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Babamın Saati', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Drama', 2025, '18+', false, null);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Kırık Pusula', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Drama', 2012, '16+', false, null);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Saray Sokağı', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Drama', 2021, '16+', false, null, 6);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Kuzey Işıkları', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Drama', 2019, '7+', false, 'LAST_CHANCE', 5);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('İkinci Şans', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Drama', 2018, '18+', false, null, 4);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Dosya 41', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Polisiye', 2012, '18+', false, null, 4);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Körfez Cinayetleri', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Polisiye', 2013, '13+', false, null, 1);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Sorgu Odası', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Polisiye', 2021, '7+', false, null, 3);

update series set badge = 'NEW_EPISODE' where name = 'Büyük Yarışma';
update series set badge = 'NEW_SEASON_SOON' where name in ('Staj Günlüğü', 'Saray Sokağı');

insert into home_row (title, position, layout) values ('İzlemeye Devam Et', 7, 'CONTINUE_WATCHING');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, 14 from home_row r, series c where r.position = 7 and c.name = 'Bahçeli Ev';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, 35 from home_row r, movie c where r.position = 7 and c.name = 'Sonradan Anlarsın';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, 33 from home_row r, series c where r.position = 7 and c.name = 'Büyücü Okulu 9';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, 61 from home_row r, movie c where r.position = 7 and c.name = 'Yaz Planı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, 30 from home_row r, series c where r.position = 7 and c.name = 'Caminandes';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, 45 from home_row r, series c where r.position = 7 and c.name = 'Gizem Kulübü';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, 51 from home_row r, series c where r.position = 7 and c.name = 'Zaman Terzisi';

insert into home_row (title, position, layout) values ('Gelsin Diziler', 8, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 8 and c.name = 'Komşu Daire';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 8 and c.name = 'Caminandes';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 8 and c.name = 'Tuz ve Rüzgâr';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 8 and c.name = 'Kahve Molası';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 8 and c.name = 'Mahalle Fırını';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 8 and c.name = 'Perili Fener';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 8 and c.name = 'Ay Tavşanı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 8 and c.name = 'Yirmi Altı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, series c where r.position = 8 and c.name = 'Küçük Kâşifler';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 8 and c.name = 'Kasaba';

insert into home_row (title, position, layout) values ('Animasyon', 9, 'STANDARD');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 9 and c.name = 'Big Buck Bunny';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 9 and c.name = 'Denizaltı Kedisi';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 9 and c.name = 'Yıldız Tozu';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 9 and c.name = 'Robot Komşum';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 9 and c.name = 'Küçük Kâşifler';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 9 and c.name = 'Caminandes';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 9 and c.name = 'Huysuz Komşu';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 9 and c.name = 'Bulut Gezginleri';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 9 and c.name = 'Kayıp Balon';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 9 and c.name = 'Cesur Kirpi';

insert into home_row (title, position, layout) values ('Netflix''teki Yeni İçerikler', 10, 'STANDARD');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 10 and c.name = 'Yıldız Tozu';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 10 and c.name = 'Kilitli Köşk';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 10 and c.name = 'Uzak Liman';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 10 and c.name = 'Kasaba';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 10 and c.name = 'Yirmi Altı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 10 and c.name = 'Robot Komşum';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 10 and c.name = 'Cam Şehir';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 10 and c.name = 'Liman İşleri';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, series c where r.position = 10 and c.name = 'Kuzey Işıkları';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 10 and c.name = 'Ev Baştan';

insert into home_row (title, position, layout) values ('O Adamın Güvenilmez Olduğu Belliydi', 11, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 11 and c.name = 'Kilitli Köşk';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 11 and c.name = 'Neon Dedektif';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 11 and c.name = 'Üç Anahtar';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 11 and c.name = 'Ters Köşe';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 11 and c.name = 'Babamın Saati';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 11 and c.name = 'Kasaba';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 11 and c.name = 'Saray Sokağı';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 11 and c.name = 'Sonradan Anlarsın';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 11 and c.name = 'Kırık Pusula';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 11 and c.name = 'Tuz ve Rüzgâr';

insert into home_row (title, position, layout) values ('Sonsuza Kadar İzleyebileceğiniz Diziler', 12, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 12 and c.name = 'Mantar Ormanı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 12 and c.name = 'Caminandes';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 12 and c.name = 'Siyah Kıyı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 12 and c.name = 'Bahçeli Ev';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 12 and c.name = 'Ay Tavşanı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 12 and c.name = 'Saray Sokağı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 12 and c.name = 'Küçük Kâşifler';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 12 and c.name = 'Derin Mavi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, series c where r.position = 12 and c.name = 'Üç Anahtar';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 12 and c.name = 'Mutfak Düellosu';

insert into home_row (title, position, layout) values ('Türkiye''de Bugünün Top 10 Film Listesi', 13, 'TOP_TEN');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 13 and c.name = 'Big Buck Bunny';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 13 and c.name = 'Kırık Pusula';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 13 and c.name = 'Babamın Saati';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 13 and c.name = 'Ters Köşe';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 13 and c.name = 'Cesur Kirpi';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 13 and c.name = 'Uzak Liman';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 13 and c.name = 'Liman İşleri';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 13 and c.name = 'Sessiz Bodrum';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 13 and c.name = 'Eski Fotoğraf';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 13 and c.name = 'Davetsiz Misafir';

insert into home_row (title, position, layout) values ('Herkes Tarafından Çok Sevilenler', 14, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 14 and c.name = 'Staj Günlüğü';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 14 and c.name = 'Derin Mavi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 14 and c.name = 'İkinci Şans';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 14 and c.name = 'Big Buck Bunny';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 14 and c.name = 'Ece Lizbon’da';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 14 and c.name = 'Sorgu Odası';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 14 and c.name = 'Cesur Kirpi';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 14 and c.name = 'Denizaltı Kedisi';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 14 and c.name = 'Tatil Kazası';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 14 and c.name = 'Gece Vardiyası';

insert into home_row (title, position, layout) values ('Fantastik Diziler', 15, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 15 and c.name = 'Üç Anahtar';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 15 and c.name = 'Gece Kanatları';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 15 and c.name = 'Büyücü Okulu 9';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 15 and c.name = 'Ejder Vadisi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 15 and c.name = 'Perili Fener';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 15 and c.name = 'Mantar Ormanı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 15 and c.name = 'Kilitli Köşk';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 15 and c.name = 'Bulut Gezginleri';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, series c where r.position = 15 and c.name = 'Ay Tavşanı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 15 and c.name = 'Gizem Kulübü';

insert into home_row (title, position, layout) values ('Gece Kanatları adlı yapımı izleyenlere öneriler', 16, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 16 and c.name = 'Yirmi Altı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 16 and c.name = 'Robot Komşum';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 16 and c.name = 'Dosya 41';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 16 and c.name = 'Ay Tavşanı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 16 and c.name = 'Staj Günlüğü';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 16 and c.name = 'Derin Mavi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 16 and c.name = 'Kilitli Köşk';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 16 and c.name = 'Cesur Kirpi';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 16 and c.name = 'Sintel';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 16 and c.name = 'Yanlış Düğün';

insert into home_row (title, position, layout) values ('Genç Yetişkinlere Yönelik Filmler ve Diziler', 17, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 17 and c.name = 'Ay Tavşanı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 17 and c.name = 'Staj Günlüğü';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 17 and c.name = 'Gece Kanatları';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 17 and c.name = 'Buzul Çağrısı';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 17 and c.name = 'Yıldız Tozu';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 17 and c.name = 'Caminandes';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 17 and c.name = 'Bulut Gezginleri';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 17 and c.name = 'Büyücü Okulu 9';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 17 and c.name = 'Kayıp Harita';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 17 and c.name = 'Sorgu Odası';

insert into home_row (title, position, layout) values ('Tekrar Tekrar İzlenen Diziler', 18, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 18 and c.name = 'Küçük Kâşifler';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 18 and c.name = 'Gizem Kulübü';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 18 and c.name = 'Bahçeli Ev';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 18 and c.name = 'Ofis Halleri';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 18 and c.name = 'Üç Anahtar';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 18 and c.name = 'Gece Kanatları';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 18 and c.name = 'Aşk Adası Kuzey';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 18 and c.name = 'Ejder Vadisi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, series c where r.position = 18 and c.name = 'Caminandes';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 18 and c.name = 'Sorgu Odası';

insert into home_row (title, position, layout) values ('Yaz Planı adlı yapımı izleyenlere öneriler', 19, 'STANDARD');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 19 and c.name = 'Müdür Kayıp';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 19 and c.name = 'Komik Miras';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 19 and c.name = 'Kuzey Işıkları';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 19 and c.name = 'Siyah Kıyı';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 19 and c.name = 'Davetsiz Misafir';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 19 and c.name = 'Kırık Pusula';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 19 and c.name = 'Komşu Daire';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 19 and c.name = 'Sonradan Anlarsın';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, series c where r.position = 19 and c.name = 'Ece Lizbon’da';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 19 and c.name = 'Yeni Çırak';

insert into home_row (title, position, layout) values ('Kahve Molası adlı yapımı izleyenlere öneriler', 20, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 20 and c.name = 'Mahalle Fırını';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 20 and c.name = 'Liman İşleri';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 20 and c.name = 'Yaz Planı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 20 and c.name = 'Kahve Molası';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 20 and c.name = 'Siyah Kıyı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 20 and c.name = 'Staj Günlüğü';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 20 and c.name = 'Tatlı Telaş';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 20 and c.name = 'Yeni Çırak';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 20 and c.name = 'Yanlış Düğün';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 20 and c.name = 'Komik Miras';

insert into home_row (title, position, layout) values ('Çocuklar için Büyü ve Sihir', 21, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 21 and c.name = 'Küçük Kâşifler';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 21 and c.name = 'Zaman Terzisi';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 21 and c.name = 'Sintel';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 21 and c.name = 'Yıldız Tozu';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 21 and c.name = 'Ejder Vadisi';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 21 and c.name = 'Huysuz Komşu';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 21 and c.name = 'Bulut Gezginleri';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 21 and c.name = 'Ay Tavşanı';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 21 and c.name = 'Cesur Kirpi';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 21 and c.name = 'Denizaltı Kedisi';

insert into home_row (title, position, layout) values ('Çok Sıkıldım Diyenlere Özel Öneriler', 22, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 22 and c.name = 'Gece Kanatları';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 22 and c.name = 'Neon Dedektif';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 22 and c.name = 'Kasaba';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 22 and c.name = 'Yirmi Altı';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 22 and c.name = 'Cesur Kirpi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 22 and c.name = 'Mantar Ormanı';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 22 and c.name = 'Cam Şehir';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 22 and c.name = 'Büyük Yarışma';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 22 and c.name = 'Sonradan Anlarsın';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 22 and c.name = 'Aşk Adası Kuzey';

insert into home_row (title, position, layout) values ('Mısırlar Hazırsa Film Başlasın', 23, 'STANDARD');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 23 and c.name = 'Sisli Göl';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 23 and c.name = 'Son Tren';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 23 and c.name = 'Sessiz Bodrum';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 23 and c.name = 'Yeni Çırak';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 23 and c.name = 'Son Kat';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 23 and c.name = 'Huysuz Komşu';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 23 and c.name = 'Davetsiz Misafir';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 23 and c.name = 'Eski Fotoğraf';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 23 and c.name = 'Komik Miras';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 23 and c.name = 'Tears of Steel';

insert into home_row (title, position, layout) values ('Kahkaha Tufanı Filmler', 24, 'STANDARD');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 24 and c.name = 'Tatlı Telaş';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 24 and c.name = 'Yeni Çırak';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 24 and c.name = 'Liman İşleri';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 24 and c.name = 'Tatil Kazası';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 24 and c.name = 'Müdür Kayıp';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 24 and c.name = 'Komik Miras';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 24 and c.name = 'Davetsiz Misafir';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 24 and c.name = 'Yanlış Düğün';

insert into home_row (title, position, layout) values ('Çocuklar İçin Animasyon', 25, 'STANDARD');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 25 and c.name = 'Yıldız Tozu';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 25 and c.name = 'Denizaltı Kedisi';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 25 and c.name = 'Huysuz Komşu';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 25 and c.name = 'Bulut Gezginleri';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 25 and c.name = 'Caminandes';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 25 and c.name = 'Big Buck Bunny';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 25 and c.name = 'Küçük Kâşifler';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 25 and c.name = 'Cesur Kirpi';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 25 and c.name = 'Kayıp Balon';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 25 and c.name = 'Ay Tavşanı';

insert into home_row (title, position, layout) values ('Bunları Seveceğini Düşünüyoruz', 26, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 26 and c.name = 'Caminandes';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 26 and c.name = 'Son Kat';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 26 and c.name = 'Sonradan Anlarsın';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 26 and c.name = 'Huysuz Komşu';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 26 and c.name = 'Eski Fotoğraf';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 26 and c.name = 'Ters Köşe';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 26 and c.name = 'Kilitli Köşk';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 26 and c.name = 'Bulut Gezginleri';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 26 and c.name = 'Sisli Göl';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 26 and c.name = 'Tatlı Telaş';

insert into home_row (title, position, layout) values ('Kısa Kısa Bölümler, Bol Bol Kahkaha', 27, 'EPISODE');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, 'Yeni Komşu', 47, null from home_row r, series c where r.position = 27 and c.name = 'Yirmi Altı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, 'Büyük Plan', 31, null from home_row r, series c where r.position = 27 and c.name = 'Mahalle Fırını';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, 'Yanlış Numara', 24, null from home_row r, series c where r.position = 27 and c.name = 'Komşu Daire';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, 'Sürpriz Misafir', 44, null from home_row r, series c where r.position = 27 and c.name = 'Ofis Halleri';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, 'Kayıp Anahtar', 44, null from home_row r, series c where r.position = 27 and c.name = 'Kahve Molası';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, 'Uzun Gece', 27, null from home_row r, series c where r.position = 27 and c.name = 'Staj Günlüğü';

insert into home_row (title, position, layout) values ('Neon Dedektif adlı yapımı izleyenlere öneriler', 28, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 28 and c.name = 'Üç Anahtar';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 28 and c.name = 'Kasaba';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 28 and c.name = 'Sorgu Odası';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 28 and c.name = 'Körfez Cinayetleri';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 28 and c.name = 'Ters Köşe';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 28 and c.name = 'Kilitli Köşk';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 28 and c.name = 'Dosya 41';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 28 and c.name = 'Neon Dedektif';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 28 and c.name = 'Son Tren';

insert into home_row (title, position, layout) values ('2026''da En Çok İzlenenler', 29, 'STANDARD');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 29 and c.name = 'Buzul Çağrısı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 29 and c.name = 'Bulut Gezginleri';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 29 and c.name = 'Üç Anahtar';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 29 and c.name = 'Müdür Kayıp';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 29 and c.name = 'Dosya 41';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 29 and c.name = 'Denizaltı Kedisi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 29 and c.name = 'Komşu Daire';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 29 and c.name = 'Tears of Steel';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, series c where r.position = 29 and c.name = 'Kahve Molası';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 29 and c.name = 'Tuz ve Rüzgâr';

insert into home_row (title, position, layout) values ('Tekrar Tekrar İzlenen Filmler', 30, 'STANDARD');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 30 and c.name = 'Uzak Liman';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 30 and c.name = 'Müdür Kayıp';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 30 and c.name = 'Son Kat';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 30 and c.name = 'Sisli Göl';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 30 and c.name = 'Kayıp Balon';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 30 and c.name = 'Mektuplar';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 30 and c.name = 'Gece Vardiyası';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 30 and c.name = 'Ters Köşe';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 30 and c.name = 'Sonradan Anlarsın';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 30 and c.name = 'Huysuz Komşu';

insert into home_row (title, position, layout) values ('Reality, Varyete ve Talk Şovlar', 31, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 31 and c.name = 'Büyük Yarışma';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 31 and c.name = 'Mutfak Düellosu';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 31 and c.name = 'Ev Baştan';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 31 and c.name = 'Derin Mavi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 31 and c.name = 'Aşk Adası Kuzey';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 31 and c.name = 'Yeni Yüzler';

insert into home_row (title, position, layout) values ('Aile Sinema Gecesi', 32, 'STANDARD');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 32 and c.name = 'Denizaltı Kedisi';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 32 and c.name = 'Liman İşleri';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 32 and c.name = 'Davetsiz Misafir';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 32 and c.name = 'Tatlı Telaş';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 32 and c.name = 'Tatil Kazası';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 32 and c.name = 'Komik Miras';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 32 and c.name = 'Yıldız Tozu';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 32 and c.name = 'Cesur Kirpi';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 32 and c.name = 'Buzul Çağrısı';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 32 and c.name = 'Big Buck Bunny';

insert into home_row (title, position, layout) values ('Komik Tipler, Eğlenceli Öyküler', 33, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 33 and c.name = 'Gizem Kulübü';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 33 and c.name = 'Tatlı Telaş';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 33 and c.name = 'Denizaltı Kedisi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 33 and c.name = 'Staj Günlüğü';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 33 and c.name = 'Mantar Ormanı';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 33 and c.name = 'Davetsiz Misafir';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 33 and c.name = 'Mahalle Fırını';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 33 and c.name = 'Tatil Kazası';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 33 and c.name = 'Yeni Çırak';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 33 and c.name = 'Liman İşleri';

insert into home_row (title, position, layout) values ('Her Duyguyu Yaşamaya Var mısın?', 34, 'STANDARD');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 34 and c.name = 'Kırık Pusula';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 34 and c.name = 'Sonradan Anlarsın';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 34 and c.name = 'Uzak Liman';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 34 and c.name = 'Kuzey Işıkları';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 34 and c.name = 'Mektuplar';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 34 and c.name = 'Babamın Saati';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 34 and c.name = 'Siyah Kıyı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 34 and c.name = 'Ece Lizbon’da';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, series c where r.position = 34 and c.name = 'İkinci Şans';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 34 and c.name = 'Saray Sokağı';

insert into home_row (title, position, layout) values ('Yeni Sezon Başlamadan Arayı Kapat', 35, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 35 and c.name = 'Ece Lizbon’da';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 35 and c.name = 'Staj Günlüğü';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 35 and c.name = 'Saray Sokağı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 35 and c.name = 'Bahçeli Ev';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 35 and c.name = 'Siyah Kıyı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 35 and c.name = 'Robot Komşum';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 35 and c.name = 'Yirmi Altı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 35 and c.name = 'Bulut Gezginleri';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, series c where r.position = 35 and c.name = 'Perili Fener';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 35 and c.name = 'Kasaba';

insert into home_row (title, position, layout) values ('Gizem Kulübü adlı yapımı izleyenlere öneriler', 36, 'STANDARD');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 36 and c.name = 'Sintel';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 36 and c.name = 'Big Buck Bunny';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 36 and c.name = 'Ay Tavşanı';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 36 and c.name = 'Huysuz Komşu';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 36 and c.name = 'Caminandes';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 36 and c.name = 'Perili Fener';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 36 and c.name = 'Buzul Çağrısı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 36 and c.name = 'Mantar Ormanı';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 36 and c.name = 'Denizaltı Kedisi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 36 and c.name = 'Gece Kanatları';

insert into home_row (title, position, layout) values ('İnternet Hayatımıza Girmeden Önce', 37, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 37 and c.name = 'Sorgu Odası';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 37 and c.name = 'Dosya 41';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 37 and c.name = 'Mektuplar';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 37 and c.name = 'Tuz ve Rüzgâr';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 37 and c.name = 'Saray Sokağı';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 37 and c.name = 'Babamın Saati';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 37 and c.name = 'Sonradan Anlarsın';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 37 and c.name = 'Üç Anahtar';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, series c where r.position = 37 and c.name = 'Körfez Cinayetleri';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 37 and c.name = 'İkinci Şans';

insert into home_row (title, position, layout) values ('Kayıp Harita adlı yapımı izleyenlere öneriler', 38, 'STANDARD');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 38 and c.name = 'Mektuplar';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 38 and c.name = 'Kum Denizi';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 38 and c.name = 'Tears of Steel';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 38 and c.name = 'Kırık Pusula';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 38 and c.name = 'Uzak Liman';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 38 and c.name = 'Kayıp Harita';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 38 and c.name = 'Cam Şehir';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 38 and c.name = 'Sonradan Anlarsın';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 38 and c.name = 'Sintel';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 38 and c.name = 'Babamın Saati';

insert into home_row (title, position, layout) values ('Yeniden İzle', 39, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 39 and c.name = 'Ofis Halleri';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 39 and c.name = 'Komşu Daire';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 39 and c.name = 'Mutfak Düellosu';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 39 and c.name = 'Yirmi Altı';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 39 and c.name = 'Sisli Göl';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 39 and c.name = 'Huysuz Komşu';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 39 and c.name = 'Küçük Kâşifler';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 39 and c.name = 'Tuz ve Rüzgâr';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, series c where r.position = 39 and c.name = 'Ev Baştan';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 39 and c.name = 'Son Tren';

insert into home_row (title, position, layout) values ('Çocuk Dizileri', 40, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 40 and c.name = 'Caminandes';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 40 and c.name = 'Gece Kanatları';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 40 and c.name = 'Bulut Gezginleri';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 40 and c.name = 'Mantar Ormanı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 40 and c.name = 'Ejder Vadisi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 40 and c.name = 'Küçük Kâşifler';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 40 and c.name = 'Zaman Terzisi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 40 and c.name = 'Gizem Kulübü';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, series c where r.position = 40 and c.name = 'Ay Tavşanı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 40 and c.name = 'Robot Komşum';

insert into home_row (title, position, layout) values ('Kitaplardan Uyarlanan Gişe Rekortmeni Drama Filmleri', 41, 'STANDARD');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 41 and c.name = 'Yaz Planı';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 41 and c.name = 'Babamın Saati';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 41 and c.name = 'Mektuplar';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 41 and c.name = 'Kırık Pusula';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 41 and c.name = 'Uzak Liman';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 41 and c.name = 'Sintel';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 41 and c.name = 'Kayıp Harita';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 41 and c.name = 'Sonradan Anlarsın';

insert into home_row (title, position, layout) values ('Adı Konmamış İlişkiler ve Kaçamaklar', 42, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 42 and c.name = 'Ece Lizbon’da';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 42 and c.name = 'Kuzey Işıkları';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 42 and c.name = 'Sonradan Anlarsın';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 42 and c.name = 'Tuz ve Rüzgâr';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 42 and c.name = 'Yaz Planı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 42 and c.name = 'Saray Sokağı';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 42 and c.name = 'Kırık Pusula';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, movie c where r.position = 42 and c.name = 'Uzak Liman';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, series c where r.position = 42 and c.name = 'İkinci Şans';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 42 and c.name = 'Mektuplar';

insert into home_row (title, position, layout) values ('İlk Bölümden Saranlar', 43, 'EPISODE');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, 'Pilot Bölüm', 22, null from home_row r, series c where r.position = 43 and c.name = 'Siyah Kıyı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, 'Pilot Bölüm', 43, null from home_row r, series c where r.position = 43 and c.name = 'Büyücü Okulu 9';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, 'Pilot Bölüm', 35, null from home_row r, series c where r.position = 43 and c.name = 'Robot Komşum';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, 'Pilot Bölüm', 20, null from home_row r, series c where r.position = 43 and c.name = 'Ev Baştan';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, 'Pilot Bölüm', 39, null from home_row r, series c where r.position = 43 and c.name = 'Saray Sokağı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, 'Pilot Bölüm', 46, null from home_row r, series c where r.position = 43 and c.name = 'Kahve Molası';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, 'Pilot Bölüm', 30, null from home_row r, series c where r.position = 43 and c.name = 'Ofis Halleri';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, 'Pilot Bölüm', 46, null from home_row r, series c where r.position = 43 and c.name = 'Ejder Vadisi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, 'Pilot Bölüm', 33, null from home_row r, series c where r.position = 43 and c.name = 'Mutfak Düellosu';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, 'Pilot Bölüm', 36, null from home_row r, series c where r.position = 43 and c.name = 'Zaman Terzisi';

insert into home_row (title, position, layout) values ('Dost Dediğin Korku Filmi İzlerken Belli Olur', 44, 'STANDARD');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 44 and c.name = 'Sisli Göl';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, movie c where r.position = 44 and c.name = 'Son Kat';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, movie c where r.position = 44 and c.name = 'Gece Vardiyası';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 44 and c.name = 'Eski Fotoğraf';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, movie c where r.position = 44 and c.name = 'Ters Köşe';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 44 and c.name = 'Sessiz Bodrum';

insert into home_row (title, position, layout) values ('Herkesin Konuştuğu Maratonluk Diziler', 45, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 45 and c.name = 'Staj Günlüğü';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 45 and c.name = 'Yirmi Altı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 45 and c.name = 'İkinci Şans';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 45 and c.name = 'Bahçeli Ev';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 45 and c.name = 'Küçük Kâşifler';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 45 and c.name = 'Kahve Molası';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 45 and c.name = 'Körfez Cinayetleri';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 45 and c.name = 'Ejder Vadisi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, series c where r.position = 45 and c.name = 'Ece Lizbon’da';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 45 and c.name = 'Zaman Terzisi';

insert into home_row (title, position, layout) values ('Uçuk Kaçık Aile Animasyonu', 46, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 46 and c.name = 'Gizem Kulübü';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 46 and c.name = 'Robot Komşum';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 46 and c.name = 'Ay Tavşanı';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, movie c where r.position = 46 and c.name = 'Yıldız Tozu';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 46 and c.name = 'Küçük Kâşifler';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, movie c where r.position = 46 and c.name = 'Denizaltı Kedisi';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, movie c where r.position = 46 and c.name = 'Cesur Kirpi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 46 and c.name = 'Bulut Gezginleri';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, movie c where r.position = 46 and c.name = 'Huysuz Komşu';
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, movie c where r.position = 46 and c.name = 'Big Buck Bunny';

insert into home_row (title, position, layout) values ('Keyifli ve Rahatlatıcı Diziler', 47, 'STANDARD');
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, series c where r.position = 47 and c.name = 'Siyah Kıyı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 2, c.id, null, null, null from home_row r, series c where r.position = 47 and c.name = 'Kahve Molası';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 3, c.id, null, null, null from home_row r, series c where r.position = 47 and c.name = 'Staj Günlüğü';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 4, c.id, null, null, null from home_row r, series c where r.position = 47 and c.name = 'Bahçeli Ev';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 5, c.id, null, null, null from home_row r, series c where r.position = 47 and c.name = 'Derin Mavi';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 6, c.id, null, null, null from home_row r, series c where r.position = 47 and c.name = 'Yeni Yüzler';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 7, c.id, null, null, null from home_row r, series c where r.position = 47 and c.name = 'Mutfak Düellosu';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 8, c.id, null, null, null from home_row r, series c where r.position = 47 and c.name = 'Yirmi Altı';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 9, c.id, null, null, null from home_row r, series c where r.position = 47 and c.name = 'Ev Baştan';
insert into home_row_item (row_id, position, series_id, episode_title, duration_minutes, progress_percent)
select r.id, 10, c.id, null, null, null from home_row r, series c where r.position = 47 and c.name = 'Mahalle Fırını';

insert into home_row (title, position, layout) values ('Listem', 48, 'STANDARD');
insert into home_row_item (row_id, position, movie_id, episode_title, duration_minutes, progress_percent)
select r.id, 1, c.id, null, null, null from home_row r, movie c where r.position = 48 and c.name = 'Neon Dedektif';
