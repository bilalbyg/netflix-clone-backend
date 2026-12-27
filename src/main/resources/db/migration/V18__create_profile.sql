create table profile (
    id         uuid primary key default uuidv7(),
    -- belongs to the identity module, so there is no foreign key on purpose (ADR 0014)
    account_id uuid        not null,
    name       varchar(50) not null,
    is_kids    boolean     not null,
    avatar     varchar(20) not null check (avatar in ('CLASSIC', 'KIDS', 'BLUE', 'GREEN', 'YELLOW')),
    created_at timestamptz not null default now()
);

create index profile_account_id_idx on profile (account_id);
