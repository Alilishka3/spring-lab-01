package kz.iitu.testinglab.task;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Task 9 and the additional challenge. Endpoints and error paths of TaskController that the first
 * JaCoCo report showed as never executed: PATCH, DELETE, the paged list, and the mapping of the
 * service-layer exceptions to 409 and 400.
 */
@Tag("slice")
@WebMvcTest(TaskController.class)
class TaskControllerBranchTest {

    private static final LocalDateTime CREATED = LocalDateTime.of(2026, 12, 1, 9, 30);

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TaskService service;

    @Test
    @DisplayName("POST of a duplicate title: the DuplicateTaskException of the service becomes 409 Conflict")
    void duplicateMapsTo409() throws Exception {
        when(service.create("Buy milk")).thenThrow(new DuplicateTaskException("Buy milk"));

        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Buy milk\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate task"));
    }

    @Test
    @DisplayName("POST with a malformed JSON body returns 400")
    void malformedJsonReturns400() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content("{\"title\":"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PATCH /api/tasks/{id}/completed returns the updated task")
    void patchCompleted() throws Exception {
        when(service.updateCompleted(1L, true)).thenReturn(new Task(1L, "Write tests", true, CREATED));

        mvc.perform(patch("/api/tasks/1/completed").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"completed\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    @DisplayName("PATCH without the completed field returns 400 and the service is not called")
    void patchWithoutFlagReturns400() throws Exception {
        mvc.perform(patch("/api/tasks/1/completed").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verify(service, never()).updateCompleted(anyLong(), anyBoolean());
    }

    @Test
    @DisplayName("PATCH of a missing task returns 404")
    void patchMissingReturns404() throws Exception {
        when(service.updateCompleted(77L, true)).thenThrow(new TaskNotFoundException(77L));

        mvc.perform(patch("/api/tasks/77/completed").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"completed\":true}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE returns 204, and 404 for a missing task")
    void deleteReturns204Or404() throws Exception {
        mvc.perform(delete("/api/tasks/1")).andExpect(status().isNoContent());
        verify(service).delete(1L);

        doThrow(new TaskNotFoundException(2L)).when(service).delete(2L);
        mvc.perform(delete("/api/tasks/2")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/tasks/paged returns content and page metadata")
    void pagedReturnsMetadata() throws Exception {
        when(service.findPage(0, 2, "title", "desc")).thenReturn(new PageImpl<>(
                List.of(new Task(2L, "B", false, CREATED), new Task(1L, "A", false, CREATED)),
                PageRequest.of(0, 2), 3));

        mvc.perform(get("/api/tasks/paged?page=0&size=2&sort=title&direction=desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.last").value(false));
    }

    @Test
    @DisplayName("GET /api/tasks/paged with an invalid page: IllegalArgumentException of the service becomes 400")
    void pagedInvalidReturns400() throws Exception {
        when(service.findPage(-1, 10, "id", "asc"))
                .thenThrow(new IllegalArgumentException("page must be 0 or greater"));

        mvc.perform(get("/api/tasks/paged?page=-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("page must be 0 or greater"));
    }

    @Test
    @DisplayName("GET /api/tasks/paged with a non-numeric page returns 400")
    void pagedNonNumericReturns400() throws Exception {
        mvc.perform(get("/api/tasks/paged?page=abc")).andExpect(status().isBadRequest());
    }
}
