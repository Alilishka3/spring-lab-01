# Spring Lab Library — RWPSF 3305

Midterm (РК) project for *Web Application Development with Spring Framework*, IITU.
Author: Altai Ali, IT1-2409IS.

One Spring Boot 4.1 application that grew through laboratory works 1–10:

| Lab | Topic | Variant |
|-----|-------|---------|
| 1 | First Spring Boot app, REST controller | 2 — `GET /api/reverse` |
| 2 | IoC container, DI, scopes, life cycle | 2 — `reversed` notifier |
| 3 | YAML, profiles, `@ConfigurationProperties`, Actuator | 2 — `app.pagination` |
| 4 | Spring AOP: logging, timing, audit, self-invocation | 1 — call counter aspect |
| 5 | Spring MVC: REST + page controllers, static resources | 1 — `GET /api/books/search` |
| 6 | Forms, Bean Validation, i18n, `@ControllerAdvice` | 1 — ISBN constraint |
| 7 | REST API: DTOs, ProblemDetail, OpenAPI/Swagger UI | 1 — paging |
| 8 | PostgreSQL, JPA entities and associations, Spring Data repositories, paging | 1 — `Publisher` entity, `GET /api/books/by-publisher` |
| 9 | Transactions and Flyway (separate project `lab9-transactions`) | — |
| 10 | Spring Security: Flyway V1-V5, database users, BCrypt, roles, CSRF | 1 - custom login page |

## Run

Lab 8 needs PostgreSQL 16 with a `springlab` database owned by the user `springlab` / `springlab`:

```sql
create user springlab with password 'springlab';
create database springlab owner springlab;
```

```bash
./mvnw spring-boot:run            # Windows: mvnw.cmd spring-boot:run
```

* Site: http://localhost:8080/ and http://localhost:8080/books
* API docs: http://localhost:8080/swagger-ui.html
* Lab 8: `GET /api/books?page=1&size=3&sort=year,desc`, `GET /api/books/slice`,
  `GET /api/lab8/queries`, `POST /api/lab8/archive?year=1990`, `GET /api/lab8/n-plus-one?fetch=false|true`

## Lab 10

The schema is now created by Flyway (`src/main/resources/db/migration`, V1-V5), Hibernate only validates it.
If the `springlab` database still holds tables created by Hibernate in lab 8, empty it once:

```sql
drop schema public cascade;
create schema public authorization springlab;
```

| User | Password | Roles |
|------|----------|-------|
| user | user123 | USER |
| admin | admin123 | USER, ADMIN |

CSRF check: `powershell -ExecutionPolicy Bypass -File lab10\csrf-test.ps1`
