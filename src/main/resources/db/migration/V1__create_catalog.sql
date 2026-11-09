-- The lab 8 schema, written by hand. Until now Hibernate created it (ddl-auto: create-drop),
-- from lab 10 on Flyway owns it and Hibernate only validates it.
create table author (
    id      bigserial    primary key,
    name    varchar(100) not null unique,
    country varchar(60)
);

create table publisher (
    id   bigserial    primary key,
    name varchar(100) not null unique,
    city varchar(60)
);

create table tag (
    id   bigserial   primary key,
    name varchar(40) not null unique
);

create table book (
    id           bigserial    primary key,
    title        varchar(120) not null,
    genre        varchar(20)  not null,
    year         integer      not null,
    isbn         varchar(13),
    archived     boolean      not null default false,
    created_at   timestamp(6) with time zone,
    version      bigint       not null default 0,
    author_id    bigint references author (id),
    publisher_id bigint references publisher (id)
);

create table book_tag (
    book_id bigint not null references book (id),
    tag_id  bigint not null references tag (id),
    primary key (book_id, tag_id)
);
