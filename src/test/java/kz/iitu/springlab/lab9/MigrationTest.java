package kz.iitu.springlab.lab9;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

// Task E (in-memory DB part). Restart check is done with the "filedb" profile, see README.
class MigrationTest extends BaseLabTest {

    @Test
    void allMigrationsApplied() {
        List<Map<String, Object>> history = jdbcTemplate.queryForList(
                "SELECT \"version\", \"description\", \"success\" FROM \"flyway_schema_history\" ORDER BY \"installed_rank\"");
        history.forEach(row -> System.out.println(">>> " + row));

        // Flyway 11 also writes a row "<< Flyway Schema History table created >>" with version = null
        assertThat(history).extracting(r -> r.get("version")).filteredOn(v -> v != null)
                .containsExactly("1", "2", "3", "4");
        assertThat(history).allMatch(r -> Boolean.TRUE.equals(r.get("success")));
    }

    @Test
    void statusColumnAndIndexExist() {
        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM accounts WHERE owner_name = 'Alice'", String.class);
        Integer indexCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.INDEXES WHERE INDEX_NAME = 'IDX_ACCOUNTS_OWNER_NAME'", Integer.class);

        System.out.println(">>> status=" + status + ", index found=" + indexCount);
        assertThat(status).isEqualTo("ACTIVE");
        assertThat(indexCount).isEqualTo(1);
    }
}
