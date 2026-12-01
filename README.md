# Lab 9 - Spring transactions + Flyway

Spring Boot 3.3.5, Java 17, Spring Data JPA, H2, Flyway.

## Run all tests
IntelliJ: right click `src/test/java` -> Run 'All Tests'
or: `mvn test`

| Test class | Task |
|---|---|
| TransferServiceTest | A - transfer, rollback, checked exception / rollbackFor |
| PropagationTest | B - REQUIRED vs REQUIRES_NEW |
| IsolationTest | C - READ_COMMITTED vs REPEATABLE_READ |
| OptimisticLockingTest | D - @Version conflict |
| MigrationTest | E - flyway_schema_history, status column, index |

## Task E: restart check (file database)
Run `TaskERestartDemo` (green arrow next to main) - it starts the app with profile `filedb`
(file DB in ./data, no web server) and prints flyway_schema_history.
1. Delete the `data` folder. Put `spring.flyway.target=3` into application-filedb.properties.
   Run -> V1-V3 applied.
2. Run again -> "Schema PUBLIC is up to date. No migration necessary."
3. Remove the `spring.flyway.target` line, run -> only V4 applied.

## REST
- GET  http://localhost:8080/api/accounts
- POST http://localhost:8080/api/transfers?from=1&to=2&amount=100.00
- H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:txlab`, user `sa`)
