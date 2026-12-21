alter table home_row add column layout varchar(20) not null default 'STANDARD';

update movie set badge = 'LAST_CHANCE' where name = 'Kayıp Harita';

insert into home_row (title, position, layout) values ('Yeni Neslin Tekrar Tekrar İzlediği Filmler', 4, 'STANDARD');
insert into home_row_item (row_id, position, movie_id)
select r.id, 1, c.id from home_row r, movie c where r.position = 4 and c.name = 'Cam Şehir';
insert into home_row_item (row_id, position, movie_id)
select r.id, 2, c.id from home_row r, movie c where r.position = 4 and c.name = 'Yeni Çırak';
insert into home_row_item (row_id, position, movie_id)
select r.id, 3, c.id from home_row r, movie c where r.position = 4 and c.name = 'Kayıp Harita';
insert into home_row_item (row_id, position, movie_id)
select r.id, 4, c.id from home_row r, movie c where r.position = 4 and c.name = 'Son Tren';
insert into home_row_item (row_id, position, movie_id)
select r.id, 5, c.id from home_row r, movie c where r.position = 4 and c.name = 'Yaz Planı';
insert into home_row_item (row_id, position, movie_id)
select r.id, 6, c.id from home_row r, movie c where r.position = 4 and c.name = 'Ters Köşe';
insert into home_row_item (row_id, position, movie_id)
select r.id, 7, c.id from home_row r, movie c where r.position = 4 and c.name = 'Liman İşleri';
insert into home_row_item (row_id, position, movie_id)
select r.id, 8, c.id from home_row r, movie c where r.position = 4 and c.name = 'Huysuz Komşu';
insert into home_row_item (row_id, position, movie_id)
select r.id, 9, c.id from home_row r, movie c where r.position = 4 and c.name = 'Buzul Çağrısı';
insert into home_row_item (row_id, position, movie_id)
select r.id, 10, c.id from home_row r, movie c where r.position = 4 and c.name = 'Sintel';

insert into home_row (title, position, layout) values ('Sadece Netflix''te', 5, 'STANDARD');
insert into home_row_item (row_id, position, series_id)
select r.id, 1, c.id from home_row r, series c where r.position = 5 and c.name = 'Tuz ve Rüzgâr';
insert into home_row_item (row_id, position, movie_id)
select r.id, 2, c.id from home_row r, movie c where r.position = 5 and c.name = 'Sonradan Anlarsın';
insert into home_row_item (row_id, position, series_id)
select r.id, 3, c.id from home_row r, series c where r.position = 5 and c.name = 'Üç Anahtar';
insert into home_row_item (row_id, position, movie_id)
select r.id, 4, c.id from home_row r, movie c where r.position = 5 and c.name = 'Kum Denizi';
insert into home_row_item (row_id, position, series_id)
select r.id, 5, c.id from home_row r, series c where r.position = 5 and c.name = 'Derin Mavi';
insert into home_row_item (row_id, position, series_id)
select r.id, 6, c.id from home_row r, series c where r.position = 5 and c.name = 'Gece Kanatları';
insert into home_row_item (row_id, position, movie_id)
select r.id, 7, c.id from home_row r, movie c where r.position = 5 and c.name = 'Neon Dedektif';
insert into home_row_item (row_id, position, series_id)
select r.id, 8, c.id from home_row r, series c where r.position = 5 and c.name = 'Kahve Molası';
insert into home_row_item (row_id, position, movie_id)
select r.id, 9, c.id from home_row r, movie c where r.position = 5 and c.name = 'Tatlı Telaş';
insert into home_row_item (row_id, position, series_id)
select r.id, 10, c.id from home_row r, series c where r.position = 5 and c.name = 'Caminandes';

insert into home_row (title, position, layout) values ('Türkiye''de Bugünün Top 10 Dizi Listesi', 6, 'TOP_TEN');
insert into home_row_item (row_id, position, series_id)
select r.id, 1, c.id from home_row r, series c where r.position = 6 and c.name = 'Kasaba';
insert into home_row_item (row_id, position, series_id)
select r.id, 2, c.id from home_row r, series c where r.position = 6 and c.name = 'Siyah Kıyı';
insert into home_row_item (row_id, position, series_id)
select r.id, 3, c.id from home_row r, series c where r.position = 6 and c.name = 'Ece Lizbon’da';
insert into home_row_item (row_id, position, series_id)
select r.id, 4, c.id from home_row r, series c where r.position = 6 and c.name = 'Üç Anahtar';
insert into home_row_item (row_id, position, series_id)
select r.id, 5, c.id from home_row r, series c where r.position = 6 and c.name = 'Kilitli Köşk';
insert into home_row_item (row_id, position, series_id)
select r.id, 6, c.id from home_row r, series c where r.position = 6 and c.name = 'Yirmi Altı';
insert into home_row_item (row_id, position, series_id)
select r.id, 7, c.id from home_row r, series c where r.position = 6 and c.name = 'Tuz ve Rüzgâr';
insert into home_row_item (row_id, position, series_id)
select r.id, 8, c.id from home_row r, series c where r.position = 6 and c.name = 'Komşu Daire';
insert into home_row_item (row_id, position, series_id)
select r.id, 9, c.id from home_row r, series c where r.position = 6 and c.name = 'Bahçeli Ev';
insert into home_row_item (row_id, position, series_id)
select r.id, 10, c.id from home_row r, series c where r.position = 6 and c.name = 'Gizem Kulübü';
