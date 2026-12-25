create table device (
    id               uuid primary key default uuidv7(),
    account_id       uuid        not null references account (id) on delete cascade,
    -- chosen by the client, so it is unique only within one account
    client_device_id uuid        not null,
    platform         varchar(20) not null check (platform in ('WEB', 'IOS', 'ANDROID')),
    app_version      varchar(50) not null,
    last_sign_in_at  timestamptz not null default now(),
    unique (account_id, client_device_id)
);

create table refresh_token (
    id         uuid primary key default uuidv7(),
    device_id  uuid        not null references device (id) on delete cascade,
    -- SHA-256 in hex; the token itself is never stored
    token_hash char(64)    not null unique,
    expires_at timestamptz not null,
    created_at timestamptz not null default now()
);

create index refresh_token_device_id_idx on refresh_token (device_id);
