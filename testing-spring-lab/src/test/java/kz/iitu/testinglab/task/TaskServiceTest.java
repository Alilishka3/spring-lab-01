package kz.iitu.testinglab.task;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tasks 3 and 4. A pure unit test: no Spring context, no database.
 * TaskRepository is a Mockito mock, so only the logic of TaskService is exercised.
 */
@Tag("unit")
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository repository;

    private TaskService service;
    private Task existing;

    @BeforeEach
    void setUp() {
        service = new TaskService(repository);
        existing = new Task(1L, "Write the report", false, LocalDateTime.of(2026, 12, 1, 10, 0));
    }

    @Test
    @DisplayName("create saves a new task and returns it")
    void createSavesTask() {
        when(repository.existsByTitleIgnoreCaseAndCompletedFalse("Buy milk")).thenReturn(false);
        when(repository.save(any(Task.class)))
                .thenReturn(new Task(7L, "Buy milk", false, LocalDateTime.now()));

        Task created = service.create("  Buy milk  ");

        assertNotNull(created);
        assertAll(
                () -> assertEquals(7L, created.getId()),
                () -> assertEquals("Buy milk", created.getTitle()),
                () -> assertFalse(created.isCompleted()));
        verify(repository).save(any(Task.class));             // the interaction the lab asks for
    }

    @Test
    @DisplayName("findById returns an existing task")
    void findByIdReturnsExistingTask() {
        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        Task found = service.findById(1L);

        assertEquals("Write the report", found.getTitle());
        verify(repository).findById(1L);
    }

    @Test
    @DisplayName("findById throws TaskNotFoundException when the repository returns Optional.empty()")
    void findByIdThrowsWhenMissing() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        TaskNotFoundException ex = assertThrows(TaskNotFoundException.class, () -> service.findById(42L));

        assertEquals("Task 42 not found", ex.getMessage());
        assertEquals(42L, ex.getTaskId());
        verify(repository).findById(42L);
    }

    @Test
    @DisplayName("updateCompleted marks an open task as completed and saves it")
    void updateCompletedMarksTaskDone() {
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Task updated = service.updateCompleted(1L, true);

        assertTrue(updated.isCompleted());
        verify(repository).save(existing);
    }

    @Test
    @DisplayName("updateCompleted of a missing task throws and never saves")
    void updateCompletedOfMissingTask() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> service.updateCompleted(5L, true));

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("findAll returns the tasks sorted by id")
    void findAllReturnsAllTasks() {
        Task second = new Task(2L, "Read chapter 5", true, LocalDateTime.now());
        when(repository.findAll(Sort.by("id"))).thenReturn(List.of(existing, second));

        List<Task> all = service.findAll();

        assertEquals(2, all.size());
        assertEquals(List.of(1L, 2L), all.stream().map(Task::getId).toList());
    }
}
