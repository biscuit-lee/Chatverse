-- The optional M1 search script created only derived data.
drop index if exists post_search_indx;
alter table post drop column if exists search_vector;
alter table post add column search_vector tsvector
    generated always as (to_tsvector('english', content)) stored;
create index post_search_indx on post using gin (search_vector);
