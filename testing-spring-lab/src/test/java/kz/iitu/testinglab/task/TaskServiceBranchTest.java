package kz.iitu.testinglab.task;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Task 9. Tests added after the first JaCoCo report showed these branches of TaskService in red:
 * blank title, duplicate title, unchanged completion flag, delete of a missing and of an existing task,
 * and every guard of findPage (negative page, size out of range, unknown sort property, both directions).
 */
@Tag("unit")
@ExtendWith(MockitoExtension.class)
class TaskServiceBranchTest {

    @Mock
    private TaskRepository repository;

    private TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService(repository);
    }

    @ParameterizedTest(name = "title [{0}] is rejected")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    @DisplayName("create rejects a null or blank title without touching the repository")
    void createRejectsBlankTitle(String title) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.create(title));

        assertEquals("Title must not be blank", ex.getMessage());
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("create refuses a second open task with the same title (service-layer exception)")
    void createRejectsDuplicate() {
        when(repository.existsByTitleIgnoreCaseAndCompletedFalse("Buy milk")).thenReturn(true);

        DuplicateTaskException ex = assertThrows(DuplicateTaskException.class, () -> service.create("Buy milk"));

        assertTrue(ex.getMessage().contains("Buy milk"));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("updateCompleted with the current value returns the task and does not save")
    void updateCompletedWithSameValueDoesNotSave() {
        Task done = new Task(3L, "Already done", true, LocalDateTime.now());
        when(repository.findById(3L)).thenReturn(Optional.of(done));

        Task result = service.updateCompleted(3L, true);

        assertSame(done, result);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("delete of a missing task throws and never calls deleteById")
    void deleteMissingTask() {
        when(repository.existsById(8L)).thenReturn(false);

        assertThrows(TaskNotFoundException.class, () -> service.delete(8L));

        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("delete of an existing task calls deleteById")
    void deleteExistingTask() {
        when(repository.existsById(8L)).thenReturn(true);

        service.delete(8L);

        verify(repository).deleteById(8L);
    }

    @ParameterizedTest(name = "page={0}, size={1}, sort={2} -> {3}")
    @CsvSource({
            "-1, 10,  id,      page must be 0 or greater",
            "0,  0,   id,      size must be between 1 and 100",
            "0,  101, id,      size must be between 1 and 100",
            "0,  10,  secret,  cannot sort by 'secret'"
    })
    @DisplayName("findPage rejects invalid page parameters before any query")
    void findPageRejectsInvalidParameters(int page, int size, String sort, String message) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.findPage(page, size, sort, "asc"));

        assertEquals(message, ex.getMessage());
        verifyNoInteractions(repository);
    }

    @ParameterizedTest(name = "direction [{0}] -> {1}")
    @CsvSource({"desc, DESC", "DESC, DESC", "asc, ASC", "anything, ASC"})
    @DisplayName("findPage builds the PageRequest with the requested sort direction")
    void findPagePassesSortDirection(String direction, Sort.Direction expected) {
        Page<Task> empty = new PageImpl<>(List.of());
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        when(repository.findAll(captor.capture())).thenReturn(empty);

        service.findPage(2, 5, "title", direction);

        Pageable used = captor.getValue();
        assertEquals(2, used.getPageNumber());
        assertEquals(5, used.getPageSize());
        assertEquals(expected, used.getSort().getOrderFor("title").getDirection());
    }
}
