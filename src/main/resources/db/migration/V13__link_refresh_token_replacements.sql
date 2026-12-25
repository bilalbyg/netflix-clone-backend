-- The token that a used one was swapped for. While the replacement is unused, its answer may have been lost.
alter table refresh_token add column replaced_by uuid unique references refresh_token (id) on delete set null;
