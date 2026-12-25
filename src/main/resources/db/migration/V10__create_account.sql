create table account (
    id            uuid primary key default uuidv7(),
    email         varchar(254) not null unique,
    password_hash varchar(100) not null,
    created_at    timestamptz  not null default now()
);
