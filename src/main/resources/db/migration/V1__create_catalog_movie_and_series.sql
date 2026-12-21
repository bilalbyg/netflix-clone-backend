create table movie (
    id              uuid primary key default uuidv7(),
    name            varchar(200)  not null,
    description     varchar(2000) not null,
    attribution     varchar(300)  not null,
    attribution_url varchar(500)  not null,
    featured        boolean       not null default false,
    created_at      timestamptz   not null default now()
);

create table series (
    id              uuid primary key default uuidv7(),
    name            varchar(200)  not null,
    description     varchar(2000) not null,
    attribution     varchar(300)  not null,
    attribution_url varchar(500)  not null,
    featured        boolean       not null default false,
    created_at      timestamptz   not null default now()
);
