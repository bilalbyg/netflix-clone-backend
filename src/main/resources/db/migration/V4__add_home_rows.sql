alter table movie
    add column top10 boolean not null default false,
    add column badge varchar(30);

alter table series
    add column top10 boolean not null default false,
    add column badge varchar(30);

create table home_row (
    id       uuid primary key default uuidv7(),
    title    varchar(200) not null,
    position integer      not null unique
);

-- A row mixes films and series, so each item points to exactly one of the two tables.
create table home_row_item (
    id        uuid primary key default uuidv7(),
    row_id    uuid    not null references home_row (id),
    position  integer not null,
    movie_id  uuid references movie (id),
    series_id uuid references series (id),
    unique (row_id, position),
    check (num_nonnulls(movie_id, series_id) = 1)
);

-- Placeholder titles: none of them is a real production.
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Neon Dedektif', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Polisiye', 2024, '13+', true, 'NEW');
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Siyah Kıyı', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Romantik', 2023, '13+', false, 'NEW', 2);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Kasaba', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Gerilim', 2022, '18+', true, 'NEW', 3);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Yeni Çırak', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Komedi', 2019, '7+', true, null);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Gece Kanatları', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Fantastik', 2018, '16+', false, null, 6);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Kilitli Köşk', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Gizem', 2020, '13+', false, null, 3);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Cam Şehir', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Bilim Kurgu', 2021, '13+', false, null);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Son Tren', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Aksiyon', 2022, '16+', false, null);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Tuz ve Rüzgâr', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Drama', 2024, '13+', false, null, 1);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Kayıp Harita', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Macera', 2017, '7+', false, null);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Bahçeli Ev', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Aile', 2016, '7+', false, null, 7);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Sonradan Anlarsın', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Drama', 2025, '13+', true, 'NEW');
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Liman İşleri', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Komedi', 2019, '13+', false, null);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Ece Lizbon’da', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Romantik', 2024, '13+', false, 'NEW_SEASON_SOON', 4);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Yirmi Altı', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Komedi', 2021, '13+', false, null, 5);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Komşu Daire', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Komedi', 2020, '13+', false, null, 2);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Yaz Planı', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Romantik', 2023, '7+', false, null);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Kahve Molası', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Komedi', 2022, '7+', false, null, 3);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Ters Köşe', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Gerilim', 2018, '16+', false, null);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Üç Anahtar', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Gizem', 2025, '13+', false, 'NEW', 1);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Gizem Kulübü', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Animasyon', 2015, '7+', false, null, 2);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Huysuz Komşu', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Animasyon', 2018, 'Genel', false, null);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Buzul Çağrısı', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Animasyon', 2016, 'Genel', false, null);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Tatlı Telaş', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Komedi', 2023, '7+', true, null);
insert into movie (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge)
values ('Kum Denizi', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Bilim Kurgu', 2021, '13+', true, null);
insert into series (name, description, attribution, attribution_url, genre, release_year, maturity_rating, top10, badge, season_count)
values ('Derin Mavi', 'Yer tutucu açıklama.', 'Örnek içerik', '#', 'Belgesel', 2024, 'Genel', false, null, 2);

insert into home_row (title, position) values ('Sıradaki Önerimiz', 1);
insert into home_row_item (row_id, position, movie_id)
select r.id, 1, c.id from home_row r, movie c where r.position = 1 and c.name = 'Neon Dedektif';
insert into home_row_item (row_id, position, series_id)
select r.id, 2, c.id from home_row r, series c where r.position = 1 and c.name = 'Siyah Kıyı';
insert into home_row_item (row_id, position, series_id)
select r.id, 3, c.id from home_row r, series c where r.position = 1 and c.name = 'Kasaba';
insert into home_row_item (row_id, position, movie_id)
select r.id, 4, c.id from home_row r, movie c where r.position = 1 and c.name = 'Yeni Çırak';
insert into home_row_item (row_id, position, series_id)
select r.id, 5, c.id from home_row r, series c where r.position = 1 and c.name = 'Gece Kanatları';
insert into home_row_item (row_id, position, series_id)
select r.id, 6, c.id from home_row r, series c where r.position = 1 and c.name = 'Kilitli Köşk';
insert into home_row_item (row_id, position, movie_id)
select r.id, 7, c.id from home_row r, movie c where r.position = 1 and c.name = 'Cam Şehir';
insert into home_row_item (row_id, position, movie_id)
select r.id, 8, c.id from home_row r, movie c where r.position = 1 and c.name = 'Son Tren';
insert into home_row_item (row_id, position, series_id)
select r.id, 9, c.id from home_row r, series c where r.position = 1 and c.name = 'Tuz ve Rüzgâr';
insert into home_row_item (row_id, position, movie_id)
select r.id, 10, c.id from home_row r, movie c where r.position = 1 and c.name = 'Kayıp Harita';

insert into home_row (title, position) values ('Oda Arkadaşınla İzlemek İçin Öneriler', 2);
insert into home_row_item (row_id, position, series_id)
select r.id, 1, c.id from home_row r, series c where r.position = 2 and c.name = 'Bahçeli Ev';
insert into home_row_item (row_id, position, movie_id)
select r.id, 2, c.id from home_row r, movie c where r.position = 2 and c.name = 'Sonradan Anlarsın';
insert into home_row_item (row_id, position, movie_id)
select r.id, 3, c.id from home_row r, movie c where r.position = 2 and c.name = 'Liman İşleri';
insert into home_row_item (row_id, position, series_id)
select r.id, 4, c.id from home_row r, series c where r.position = 2 and c.name = 'Ece Lizbon’da';
insert into home_row_item (row_id, position, series_id)
select r.id, 5, c.id from home_row r, series c where r.position = 2 and c.name = 'Yirmi Altı';
insert into home_row_item (row_id, position, series_id)
select r.id, 6, c.id from home_row r, series c where r.position = 2 and c.name = 'Komşu Daire';
insert into home_row_item (row_id, position, movie_id)
select r.id, 7, c.id from home_row r, movie c where r.position = 2 and c.name = 'Yaz Planı';
insert into home_row_item (row_id, position, series_id)
select r.id, 8, c.id from home_row r, series c where r.position = 2 and c.name = 'Kahve Molası';
insert into home_row_item (row_id, position, movie_id)
select r.id, 9, c.id from home_row r, movie c where r.position = 2 and c.name = 'Ters Köşe';
insert into home_row_item (row_id, position, series_id)
select r.id, 10, c.id from home_row r, series c where r.position = 2 and c.name = 'Üç Anahtar';

insert into home_row (title, position) values ('Bugün Senin İçin Seçtiklerimiz', 3);
insert into home_row_item (row_id, position, series_id)
select r.id, 1, c.id from home_row r, series c where r.position = 3 and c.name = 'Gizem Kulübü';
insert into home_row_item (row_id, position, movie_id)
select r.id, 2, c.id from home_row r, movie c where r.position = 3 and c.name = 'Huysuz Komşu';
insert into home_row_item (row_id, position, movie_id)
select r.id, 3, c.id from home_row r, movie c where r.position = 3 and c.name = 'Buzul Çağrısı';
insert into home_row_item (row_id, position, movie_id)
select r.id, 4, c.id from home_row r, movie c where r.position = 3 and c.name = 'Tatlı Telaş';
insert into home_row_item (row_id, position, movie_id)
select r.id, 5, c.id from home_row r, movie c where r.position = 3 and c.name = 'Kum Denizi';
insert into home_row_item (row_id, position, series_id)
select r.id, 6, c.id from home_row r, series c where r.position = 3 and c.name = 'Derin Mavi';
insert into home_row_item (row_id, position, movie_id)
select r.id, 7, c.id from home_row r, movie c where r.position = 3 and c.name = 'Sintel';
insert into home_row_item (row_id, position, movie_id)
select r.id, 8, c.id from home_row r, movie c where r.position = 3 and c.name = 'Tears of Steel';
insert into home_row_item (row_id, position, movie_id)
select r.id, 9, c.id from home_row r, movie c where r.position = 3 and c.name = 'Big Buck Bunny';
insert into home_row_item (row_id, position, series_id)
select r.id, 10, c.id from home_row r, series c where r.position = 3 and c.name = 'Caminandes';
