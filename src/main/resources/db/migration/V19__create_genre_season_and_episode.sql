create table genre (
    id   uuid primary key default uuidv7(),
    name varchar(50) not null unique
);

create table genre_translation (
    genre_id uuid        not null references genre (id) on delete cascade,
    locale   varchar(2)  not null check (locale in ('en', 'fr')),
    name     varchar(50) not null,
    primary key (genre_id, locale)
);

insert into genre (name)
select genre from movie union select genre from series;

-- Every title repeated the translation of its genre. The primary key stops the migration if two titles disagree.
insert into genre_translation (genre_id, locale, name)
select g.id, t.locale, t.genre
from genre g
join (
    select m.genre as original, mt.locale, mt.genre
    from movie m join movie_translation mt on mt.movie_id = m.id
    where mt.genre is not null
    union
    select s.genre, st.locale, st.genre
    from series s join series_translation st on st.series_id = s.id
    where st.genre is not null
) t on t.original = g.name;

alter table movie add column genre_id uuid references genre (id);
alter table series add column genre_id uuid references genre (id);

update movie set genre_id = genre.id from genre where genre.name = movie.genre;
update series set genre_id = genre.id from genre where genre.name = series.genre;

alter table movie alter column genre_id set not null, drop column genre;
alter table series alter column genre_id set not null, drop column genre;
alter table movie_translation drop column genre;
alter table series_translation drop column genre;

create index movie_genre_id_idx on movie (genre_id);
create index series_genre_id_idx on series (genre_id);

create table season (
    id        uuid primary key default uuidv7(),
    series_id uuid    not null references series (id) on delete cascade,
    number    integer not null check (number > 0),
    unique (series_id, number)
);

create table episode (
    id               uuid primary key default uuidv7(),
    season_id        uuid          not null references season (id) on delete cascade,
    number           integer       not null check (number > 0),
    name             varchar(200)  not null,
    description      varchar(2000) not null,
    duration_seconds integer       not null check (duration_seconds > 0),
    unique (season_id, number)
);

create table episode_translation (
    episode_id  uuid       not null references episode (id) on delete cascade,
    locale      varchar(2) not null check (locale in ('en', 'fr')),
    name        varchar(200),
    description varchar(2000),
    primary key (episode_id, locale)
);

-- The seasons themselves are counted from now on. Placeholder series have seasons without episodes.
insert into season (series_id, number)
select s.id, n.number from series s cross join lateral generate_series(1, s.season_count) as n (number);

alter table series drop column season_count;

insert into episode (season_id, number, name, description, duration_seconds)
select season.id, e.number, e.name, e.description, e.duration_seconds
from season
join series on series.id = season.series_id and series.name = 'Caminandes'
cross join (values
    (1, 'Llama Drama', 'Koro ıssız görünen bir yolu geçmeye çalışır, ama yol göründüğü kadar kolay değildir.', 90),
    (2, 'Gran Dillama', 'Koro bir çitin öbür yanındaki yiyeceğe ulaşmaya çalışır.', 146),
    (3, 'Llamigos', 'Koro kışın lezzetli kırmızı meyveler için yavru penguen Oti ile kapışır.', 150)
) as e (number, name, description, duration_seconds)
where season.number = 1;

insert into episode_translation (episode_id, locale, description)
select episode.id, t.locale, t.description
from episode
join season on season.id = episode.season_id and season.number = 1
join series on series.id = season.series_id and series.name = 'Caminandes'
join (values
    (1, 'en', 'Koro tries to cross a road that looks deserted, but it is harder than it seems.'),
    (1, 'fr', 'Koro tente de traverser une route qui semble déserte, mais c''est plus difficile qu''il n''y paraît.'),
    (2, 'en', 'Koro tries to reach the food on the other side of a fence.'),
    (2, 'fr', 'Koro essaie d''atteindre la nourriture de l''autre côté d''une clôture.'),
    (3, 'en', 'In winter, Koro fights Oti, a baby penguin, over tasty red berries.'),
    (3, 'fr', 'En hiver, Koro affronte Oti, un bébé manchot, pour de délicieuses baies rouges.')
) as t (number, locale, description) on t.number = episode.number;
