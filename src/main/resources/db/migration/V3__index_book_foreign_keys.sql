-- PostgreSQL does not index foreign keys by itself. The catalogue filters by author
-- and variant 1 of lab 8 searches by publisher, so both get an index.
create index ix_book_author_id    on book (author_id);
create index ix_book_publisher_id on book (publisher_id);
