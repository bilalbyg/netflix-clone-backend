-- A refresh token works once. The used row stays, so a token that comes back is recognised as stolen.
alter table refresh_token add column used_at timestamptz;
