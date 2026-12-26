-- Empty means: not verified. Existing accounts never proved their email, so they start unverified too.
alter table account add column email_verified_at timestamptz;

create table email_verification (
    -- one open code per account; a new one replaces it
    account_id uuid        primary key references account (id) on delete cascade,
    code_hash  char(64)    not null,
    attempts   integer     not null default 0,
    expires_at timestamptz not null
);
