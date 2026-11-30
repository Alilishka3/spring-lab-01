-- Lab 13: loans of books, needed by the loan confirmation (@Async) and the overdue report (@Scheduled).
create table loan (
    id        bigserial    primary key,
    book_id   bigint       not null references book (id),
    member    varchar(60)  not null,
    loaned_on date         not null,
    due_date  date         not null,
    returned  boolean      not null default false
);

create index loan_due_open_idx on loan (due_date) where not returned;

-- three loans: two overdue and still out, one returned late
insert into loan (book_id, member, loaned_on, due_date, returned)
select b.id, x.member, x.loaned_on, x.due_date, x.returned
from (values ('user',  date '2026-10-01', date '2026-10-15', false),
             ('admin', date '2026-10-20', date '2026-11-03', false),
             ('user',  date '2026-09-01', date '2026-09-15', true)) as x(member, loaned_on, due_date, returned)
cross join (select min(id) as id from book) b
where b.id is not null;
