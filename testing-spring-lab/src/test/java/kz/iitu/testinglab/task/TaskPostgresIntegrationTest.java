package kz.iitu.testinglab.task;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Task 8. A full integration test against a real PostgreSQL 16 started by Testcontainers in Docker.
 * @ServiceConnection makes Spring Boot take the JDBC URL, user and password from the container, so the
 * H2 URL of application.yml is ignored and nothing depends on a PostgreSQL installed on the developer's
 * machine: the container gets a random free port and is removed after the test class.
 */
@Tag("integration")
@Testcontainers
@SpringBootTest
class TaskPostgresIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private TaskService service;

    @Autowired
    private TaskRepository repository;

    @Autowired
    private DataSource dataSource;

    @Test
    @DisplayName("the context talks to the container database, writes a task and reads it back")
    void writesAndReadsTaskInPostgres() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo("PostgreSQL");
            assertThat(connection.getMetaData().getURL()).isEqualTo(postgres.getJdbcUrl());
        }
        assertThat(postgres.getJdbcUrl()).doesNotContain(":5432/");   // a mapped random port, not a local install

        Task saved = service.create("Stored in a container");
        Task loaded = repository.findById(saved.getId()).orElseThrow();

        assertThat(loaded.getTitle()).isEqualTo("Stored in a container");
        assertThat(loaded.isCompleted()).isFalse();
        assertThat(loaded.getCreatedAt()).isNotNull();

        service.updateCompleted(saved.getId(), true);
        assertThat(service.findById(saved.getId()).isCompleted()).isTrue();
    }
}
