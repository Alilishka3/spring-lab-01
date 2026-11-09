-- The same data DevDataSeeder created in lab 8: 3 authors, 3 publishers, 4 tags, 8 books.
-- DevDataSeeder is kept, but it skips itself because the book table is no longer empty.
insert into author (name, country) values
    ('Joshua Bloch',     'USA'),
    ('Robert Martin',    'USA'),
    ('J. R. R. Tolkien', 'United Kingdom');

insert into publisher (name, city) values
    ('Addison-Wesley', 'Boston'),
    ('Prentice Hall',  'Upper Saddle River'),
    ('Allen & Unwin',  'London');

insert into tag (name) values ('java'), ('classic'), ('craftsmanship'), ('epic');

insert into book (title, genre, year, isbn, created_at, author_id, publisher_id)
select b.title, b.genre, b.year, b.isbn, now(), a.id, p.id
from (values
    ('Effective Java',               'PROGRAMMING', 2018, '9780134685991', 'Joshua Bloch',     'Addison-Wesley'),
    ('Java Puzzlers',                'PROGRAMMING', 2005, '9780321336781', 'Joshua Bloch',     'Addison-Wesley'),
    ('Java Concurrency in Practice', 'PROGRAMMING', 2006, '9780321349606', 'Joshua Bloch',     'Addison-Wesley'),
    ('Clean Code',                   'PROGRAMMING', 2008, '9780132350884', 'Robert Martin',    'Prentice Hall'),
    ('The Clean Coder',              'PROGRAMMING', 2011, '9780137081073', 'Robert Martin',    'Prentice Hall'),
    ('Clean Architecture',           'PROGRAMMING', 2017, '9780134494166', 'Robert Martin',    'Prentice Hall'),
    ('The Hobbit',                   'FANTASY',     1937, '9780547928227', 'J. R. R. Tolkien', 'Allen & Unwin'),
    ('The Fellowship of the Ring',   'FANTASY',     1954, '9780547928210', 'J. R. R. Tolkien', 'Allen & Unwin')
) as b(title, genre, year, isbn, author, publisher)
join author a on a.name = b.author
join publisher p on p.name = b.publisher;

insert into book_tag (book_id, tag_id)
select bk.id, t.id
from (values
    ('Effective Java', 'java'), ('Effective Java', 'classic'),
    ('Java Puzzlers', 'java'), ('Java Concurrency in Practice', 'java'),
    ('Clean Code', 'craftsmanship'), ('Clean Code', 'classic'),
    ('The Clean Coder', 'craftsmanship'), ('Clean Architecture', 'craftsmanship'),
    ('The Hobbit', 'epic'), ('The Fellowship of the Ring', 'epic')
) as x(title, tag)
join book bk on bk.title = x.title
join tag t on t.name = x.tag;
