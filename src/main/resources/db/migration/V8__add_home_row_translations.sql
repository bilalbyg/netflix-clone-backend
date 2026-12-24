-- home_row and home_row_item keep the Turkish original, see V7.
create table home_row_translation (
    row_id uuid         not null references home_row (id) on delete cascade,
    locale varchar(2)   not null check (locale in ('en', 'fr')),
    title  varchar(200) not null,
    primary key (row_id, locale)
);

create table home_row_item_translation (
    item_id       uuid         not null references home_row_item (id) on delete cascade,
    locale        varchar(2)   not null check (locale in ('en', 'fr')),
    episode_title varchar(200) not null,
    primary key (item_id, locale)
);
