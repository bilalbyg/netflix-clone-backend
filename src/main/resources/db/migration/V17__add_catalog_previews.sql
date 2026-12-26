-- Short silent videos that a card plays when the pointer rests on it. Most titles are invented and have none.
-- The files are in MinIO and are listed in scripts/catalog-images/previews.json. See ADR 0013.
alter table movie add column preview_url varchar(500), add column preview_credit varchar(300);
alter table series add column preview_url varchar(500), add column preview_credit varchar(300);

update movie
set preview_url = '/images/catalog-previews/' || video.file, preview_credit = '© Blender Foundation, CC BY 3.0'
from (values
    ('Big Buck Bunny', 'big-buck-bunny.webm'),
    ('Sintel', 'sintel.mp4'),
    ('Tears of Steel', 'tears-of-steel.webm')
) as video (name, file)
where movie.name = video.name;

update series
set preview_url = '/images/catalog-previews/caminandes.webm',
    preview_credit = '© P. Vazquez, B. Leonard, F. Siddi, CC BY 3.0'
where name = 'Caminandes';
