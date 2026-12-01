package kz.iitu.springlab.lab9.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

// Task E - prints flyway_schema_history after startup (only with the "filedb" profile)
@Component
@Profile("filedb")
public class SchemaHistoryPrinter implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public SchemaHistoryPrinter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        System.out.println("---- flyway_schema_history ----");
        jdbcTemplate.queryForList(
                "SELECT \"installed_rank\", \"version\", \"description\", \"installed_on\", \"success\" " +
                "FROM \"flyway_schema_history\" ORDER BY \"installed_rank\"")
                .forEach(row -> System.out.println(row));
        System.out.println("-------------------------------");
    }
}
