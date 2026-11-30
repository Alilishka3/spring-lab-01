package kz.iitu.testinglab.task;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Task 6. A slice test: @DataJpaTest starts only JPA, Hibernate, the repositories and an embedded H2
 * database. No controllers, no services, no web server. Every test runs in a transaction that is rolled
 * back at the end, so the tests do not see each other's data.
 */
@Tag("slice")
@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    private Task open;
    private Task done;

    @BeforeEach
    void saveTwoTasks() {
        open = repository.save(new Task("Write unit tests"));
        Task finished = new Task("Configure JaCoCo");
        finished.setCompleted(true);
        done = repository.save(finished);
        entityManager.flush();
        entityManager.clear();      // the next reads go to the database, not to the persistence context
    }

    @Test
    @DisplayName("two saved tasks can be read back with title and completion status preserved")
    void savedTasksAreRetrieved() {
        List<Task> all = repository.findAll();

        assertThat(all).hasSize(2);
        Task reloadedOpen = repository.findById(open.getId()).orElseThrow();
        Task reloadedDone = repository.findById(done.getId()).orElseThrow();
        assertThat(reloadedOpen.getTitle()).isEqualTo("Write unit tests");
        assertThat(reloadedOpen.isCompleted()).isFalse();
        assertThat(reloadedDone.getTitle()).isEqualTo("Configure JaCoCo");
        assertThat(reloadedDone.isCompleted()).isTrue();
        assertThat(reloadedOpen.getCreatedAt()).isNotNull();        // set by @PrePersist
    }

    @Test
    @DisplayName("derived query findByCompletedOrderByCreatedAtAsc returns only matching tasks")
    void findByCompleted() {
        assertThat(repository.findByCompletedOrderByCreatedAtAsc(false))
                .extracting(Task::getTitle).containsExactly("Write unit tests");
        assertThat(repository.findByCompletedOrderByCreatedAtAsc(true))
                .extracting(Task::getTitle).containsExactly("Configure JaCoCo");
    }

    @Test
    @DisplayName("custom JPQL query searchByTitle ignores case")
    void searchByTitleIgnoresCase() {
        assertThat(repository.searchByTitle("JACOCO"))
                .extracting(Task::getTitle).containsExactly("Configure JaCoCo");
        assertThat(repository.searchByTitle("test"))
                .extracting(Task::getTitle).containsExactly("Write unit tests");
        assertThat(repository.searchByTitle("docker")).isEmpty();
    }

    @Test
    @DisplayName("existsByTitleIgnoreCaseAndCompletedFalse sees only open tasks")
    void existsOnlyForOpenTasks() {
        assertThat(repository.existsByTitleIgnoreCaseAndCompletedFalse("write UNIT tests")).isTrue();
        assertThat(repository.existsByTitleIgnoreCaseAndCompletedFalse("Configure JaCoCo")).isFalse();
    }
}
