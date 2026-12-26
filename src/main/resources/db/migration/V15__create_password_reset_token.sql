create table password_reset_token (
    id         uuid primary key default uuidv7(),
    account_id uuid        not null references account (id) on delete cascade,
    -- SHA-256 in hex; the token itself is only in the mail
    token_hash char(64)    not null unique,
    expires_at timestamptz not null,
    used_at    timestamptz
);

create index password_reset_token_account_id_idx on password_reset_token (account_id);
