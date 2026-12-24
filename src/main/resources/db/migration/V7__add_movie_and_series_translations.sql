-- The columns of movie and series stay the Turkish original. A null column here means "use the original".
create table movie_translation (
    movie_id    uuid       not null references movie (id) on delete cascade,
    locale      varchar(2) not null check (locale in ('en', 'fr')),
    name        varchar(200),
    description varchar(2000),
    genre       varchar(50),
    primary key (movie_id, locale)
);

create table series_translation (
    series_id   uuid       not null references series (id) on delete cascade,
    locale      varchar(2) not null check (locale in ('en', 'fr')),
    name        varchar(200),
    description varchar(2000),
    genre       varchar(50),
    primary key (series_id, locale)
);
