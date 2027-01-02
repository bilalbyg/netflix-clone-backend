-- The lists read newest first and continue after the last title of the previous page.
create index movie_created_at_id_idx on movie (created_at desc, id desc);
create index series_created_at_id_idx on series (created_at desc, id desc);
