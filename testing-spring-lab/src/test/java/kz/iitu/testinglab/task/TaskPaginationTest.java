package kz.iitu.testinglab.task;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Additional challenge: pagination and sorting checked end to end on the real H2 database
 * (full context, MockMvc, no mocks), so the SQL ORDER BY / LIMIT / OFFSET really runs.
 * Five tasks: Alpha, Bravo, Charlie, Delta, Echo.
 */
@Tag("context")
@SpringBootTest
@AutoConfigureMockMvc
class TaskPaginationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TaskRepository repository;

    @BeforeEach
    void seed() {
        repository.deleteAll();
        for (String title : new String[] {"Charlie", "Alpha", "Echo", "Bravo", "Delta"}) {
            repository.save(new Task(title));
        }
    }

    @Test
    @DisplayName("first page, sorted by title ascending")
    void firstPageAscending() throws Exception {
        mvc.perform(get("/api/tasks/paged?page=0&size=2&sort=title"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].title", contains("Alpha", "Bravo")))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.last").value(false));
    }

    @Test
    @DisplayName("sorting by title descending reverses the order")
    void descendingOrder() throws Exception {
        mvc.perform(get("/api/tasks/paged?page=0&size=5&sort=title&direction=desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].title", contains("Echo", "Delta", "Charlie", "Bravo", "Alpha")));
    }

    @Test
    @DisplayName("last page boundary: page 2 of size 2 holds the single remaining task")
    void lastPageBoundary() throws Exception {
        mvc.perform(get("/api/tasks/paged?page=2&size=2&sort=title"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Echo"))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    @DisplayName("a page beyond the end is empty, not an error")
    void pageBeyondEndIsEmpty() throws Exception {
        mvc.perform(get("/api/tasks/paged?page=10&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", empty()))
                .andExpect(jsonPath("$.totalElements").value(5));
    }

    @Test
    @DisplayName("an empty table gives an empty first page")
    void emptyTable() throws Exception {
        repository.deleteAll();

        mvc.perform(get("/api/tasks/paged"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", empty()))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0));
    }

    @Test
    @DisplayName("invalid page parameters return 400")
    void invalidParameters() throws Exception {
        mvc.perform(get("/api/tasks/paged?page=-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/tasks/paged?size=0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/tasks/paged?size=500")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/tasks/paged?sort=password")).andExpect(status().isBadRequest());
    }
}
