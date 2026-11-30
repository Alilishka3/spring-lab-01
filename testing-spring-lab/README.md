# testing-spring-lab (Lab 12)

Laboratory work 12, *Testing Spring Applications*. Author: Altai Ali, IT1-2409IS.

A small task-management API (Spring Boot 4.1.1, Java 21+, H2) and a test suite that covers every level
of the testing pyramid: unit tests with JUnit 5 and Mockito, Spring slice tests, a full-context HTTP test
with RestTestClient, an integration test against PostgreSQL in Testcontainers, and a JaCoCo report.

## API

| Method | Path | Result |
|--------|------|--------|
| GET | `/api/tasks` | 200, all tasks sorted by id |
| GET | `/api/tasks/paged?page=0&size=10&sort=title&direction=desc` | 200, one page; 400 on invalid parameters |
| GET | `/api/tasks/{id}` | 200, or 404 problem+json |
| POST | `/api/tasks` body `{"title":"..."}` | 201 + Location; 400 blank title; 409 duplicate open title |
| PATCH | `/api/tasks/{id}/completed` body `{"completed":true}` | 200, 400, 404 |
| DELETE | `/api/tasks/{id}` | 204 or 404 |

Run the application: `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`), port 8090.

## Tests

Each test class carries a JUnit 5 tag, so every level can be run on its own.

| Tag | Classes | What starts |
|-----|---------|-------------|
| `unit` | `TaskServiceTest`, `TaskServiceBranchTest` | nothing: plain JUnit 5 + Mockito |
| `slice` | `TaskControllerTest`, `TaskControllerBranchTest` (`@WebMvcTest`), `TaskRepositoryTest` (`@DataJpaTest`) | only the MVC layer, or only JPA + H2 |
| `context` | `TaskRestTestClientTest` (real Tomcat on a random port), `TaskPaginationTest` | the whole application on H2 |
| `integration` | `TaskPostgresIntegrationTest` | the whole application on PostgreSQL 16 in Docker |

```bash
./mvnw test                                   # everything (Docker must be running)
./mvnw test -Dgroups=unit                     # unit tests only
./mvnw test -Dgroups=slice                    # slice tests only
./mvnw test -Dgroups=context                  # full context on H2
./mvnw test -Dgroups=integration              # Testcontainers only
./mvnw test -DexcludedGroups=integration      # all but Docker
./mvnw jacoco:report                          # rebuild the report from the last run
```

The JaCoCo HTML report is written to `target/site/jacoco/index.html` by every `test` run.
Copies of the first report (before the extra tests) and of the final one are kept in
`docs/jacoco-initial/` and `docs/jacoco-final/`.

The integration test needs only Docker: the PostgreSQL container gets a random port and is removed at the
end, so no local PostgreSQL installation is used.

## Windows note

On this machine the user folder has non-Latin letters. The JVM then cannot load a `-javaagent` from
`.m2`, and Tomcat cannot open its loopback socket. The Maven profile `windows` (activated automatically on
Windows) copies the JaCoCo and Mockito agents to `C:/Users/Public/jacoco`, writes the coverage data there,
and adds `-Djdk.net.unixdomain.tmpdir=C:/Users/Public`. On Linux and macOS the standard
`jacoco:prepare-agent` is used.
