alter table movie
    add column release_year    integer,
    add column genre           varchar(50),
    add column maturity_rating varchar(20),
    add column image_url       varchar(500);

alter table series
    add column release_year    integer,
    add column genre           varchar(50),
    add column maturity_rating varchar(20),
    add column image_url       varchar(500),
    add column season_count    integer;

update movie set genre = 'Animasyon', maturity_rating = '7+', release_year = 2008 where name = 'Big Buck Bunny';
update movie set genre = 'Fantastik', maturity_rating = '13+', release_year = 2010 where name = 'Sintel';
update movie set genre = 'Bilim Kurgu', maturity_rating = '13+', release_year = 2012 where name = 'Tears of Steel';
update movie set featured = false;

update series
set genre = 'Animasyon',
    maturity_rating = '7+',
    release_year = 2013,
    season_count = 1,
    image_url = '/catalog/caminandes.png',
    attribution = '© Blender Foundation | caminandes.com, CC BY 4.0',
    featured = true
where name = 'Caminandes';

alter table movie
    alter column release_year set not null,
    alter column genre set not null,
    alter column maturity_rating set not null;

alter table series
    alter column release_year set not null,
    alter column genre set not null,
    alter column maturity_rating set not null,
    alter column season_count set not null;
