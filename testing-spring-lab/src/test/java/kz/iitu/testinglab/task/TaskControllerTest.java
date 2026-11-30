package kz.iitu.testinglab.task;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Task 5. Only the MVC layer is started: TaskController, the exception handler, Jackson and validation.
 * TaskService is replaced by a Mockito mock (@MockitoBean, the Spring Framework 7 mechanism that
 * replaces the deprecated @MockBean). No server is started: MockMvc calls the DispatcherServlet directly.
 */
@Tag("slice")
@WebMvcTest(TaskController.class)
class TaskControllerTest {

    private static final LocalDateTime CREATED = LocalDateTime.of(2026, 12, 1, 9, 30);

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TaskService service;

    @Test
    @DisplayName("GET /api/tasks returns every task as JSON")
    void listReturnsTasks() throws Exception {
        when(service.findAll()).thenReturn(List.of(
                new Task(1L, "Write tests", false, CREATED),
                new Task(2L, "Run JaCoCo", true, CREATED)));

        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Write tests"))
                .andExpect(jsonPath("$[1].completed").value(true));
    }

    @Test
    @DisplayName("GET /api/tasks/{id} returns the task")
    void findReturnsTask() throws Exception {
        when(service.findById(1L)).thenReturn(new Task(1L, "Write tests", false, CREATED));

        mvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Write tests"))
                .andExpect(jsonPath("$.completed").value(false))
                .andExpect(jsonPath("$.createdAt").value("2026-12-01T09:30:00"));
    }

    @Test
    @DisplayName("GET /api/tasks/{id} of a task that does not exist returns 404 with a problem detail")
    void findMissingReturns404() throws Exception {
        when(service.findById(99L)).thenThrow(new TaskNotFoundException(99L));

        mvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Task not found"))
                .andExpect(jsonPath("$.detail").value("Task 99 not found"))
                .andExpect(jsonPath("$.taskId").value(99));
    }

    @Test
    @DisplayName("POST /api/tasks creates a task: 201, Location header and body")
    void createReturns201() throws Exception {
        when(service.create("Prepare the defence"))
                .thenReturn(new Task(3L, "Prepare the defence", false, CREATED));

        mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Prepare the defence\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tasks/3"))
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.title").value("Prepare the defence"));
    }

    @Test
    @DisplayName("POST /api/tasks with a blank title is rejected with 400 and the service is never called")
    void createWithBlankTitleReturns400() throws Exception {
        mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"   \"}"))
                .andExpect(status().isBadRequest());

        verify(service, never()).create(anyString());
    }
}
