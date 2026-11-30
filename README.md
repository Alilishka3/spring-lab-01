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
| 11 | Token-based security: JWT resource server, OAuth 2.1 / OIDC, RBAC, ABAC, audit | - |
| 12 | Testing: JUnit 5, Mockito, slices, RestTestClient, Testcontainers, JaCoCo (separate project `testing-spring-lab`) | - |
| 13 | Caching, @Async, @Scheduled, virtual threads vs WebFlux (second project `reactive-demo`) | 1 |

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


## Lab 11

The invoice API `GET /api/invoices/{id}` is an OAuth 2 resource server with its own stateless
SecurityFilterChain (package `kz.iitu.springlab.lab11`). Before any invoice is returned it checks:
the RS256 signature with the trusted key, `typ` = `at+jwt`, `iss`, `aud`, `exp`/`nbf`, that the token
is not an ID Token, the scope `invoices:read`, the RBAC permission of the role (task D) and the ABAC
policy (department, classification, managed device; task E). Each decision is written to the `AUDIT`
log without the token.

The tables live in the schema `library` (`currentSchema=library`), so the old lab 8 tables in
`public` are not touched.

* Task A: run `JwtSampleInspector` (main method) in IntelliJ.
* Tasks B, D, E, F: `./mvnw test` (classes `PolicyTest`, `InvoiceApiSecurityTest`).
* Live check: start the application, then `powershell -ExecutionPolicy Bypass -File lab11	oken-test.ps1`
  or the requests in `lab11/invoices.http`.
* `GET /lab11/token?kind=valid|untrusted-key|wrong-issuer|wrong-audience|expired|no-scope|id-token`
  is a classroom stand-in for the authorization server; it is switched off in the `prod` profile.

If Tomcat fails with `Unable to establish loopback connection` (Windows user name with non-Latin
letters), add the VM option `-Djdk.net.unixdomain.tmpdir=C:/Users/Public`.


## Lab 12

A separate project in `testing-spring-lab/` (task-management API). See `testing-spring-lab/README.md`:
`cd testing-spring-lab` then `./mvnw test` (all tests, Docker needed for Testcontainers),
`./mvnw test -Dgroups=unit|slice|context|integration` for one level, report in `target/site/jacoco/index.html`.

## Lab 13

Variant 1: `BookService.byId` cached in Caffeine, loan confirmation e-mail with `@Async`,
overdue report with `@Scheduled(fixedDelay = 30 s)`, load test 300 ms / pool 20 / concurrency 200.

* Cache, `@Async`, self-invocation, `@Scheduled`: start the application with its output in
  `lab13\logs\catalogue-demo.log`, then `powershell -ExecutionPolicy Bypass -File lab13\demo.ps1`.
  The cache from outside: `GET /actuator/caches`.
* Platform threads: `./mvnw spring-boot:run -Dspring-boot.run.profiles=perf`
  (or `java -jar target/spring-lab-01-0.0.1-SNAPSHOT.jar --spring.profiles.active=perf`).
* Virtual threads: the same with `--spring.threads.virtual.enabled=true`.
* WebFlux: `cd reactive-demo` then `./mvnw spring-boot:run` (Reactor Netty, port 8081).
* Measurement: `powershell -ExecutionPolicy Bypass -File lab13\measure.ps1 -Name mvc-platform -Url http://localhost:8080/api/slow`
  (oha 1.17.0 in `tools\oha.exe`, not committed: https://github.com/hatoo/oha/releases).
* Results and explanation: `docs/lab13-evidence.md`.

`/api/slow` exists only in the `perf` profile and is permitted only there (`app.lab13.permit-slow`),
so the merged code has no public slow endpoint.
