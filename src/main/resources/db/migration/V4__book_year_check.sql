-- The range from the lab 6 form validation, now also enforced by the database.
alter table book add constraint ck_book_year check (year between 1450 and 2100);
