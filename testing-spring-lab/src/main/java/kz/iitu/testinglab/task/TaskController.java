package kz.iitu.testinglab.task;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {             // constructor injection
        this.service = service;
    }

    @GetMapping                                               // 200
    public List<TaskResponse> list() {
        return service.findAll().stream().map(TaskResponse::from).toList();
    }

    @GetMapping("/paged")                                     // 200, or 400 on bad page parameters
    public TaskPageResponse page(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 @RequestParam(defaultValue = "id") String sort,
                                 @RequestParam(defaultValue = "asc") String direction) {
        return TaskPageResponse.from(service.findPage(page, size, sort, direction));
    }

    @GetMapping("/{id}")                                      // 200 or 404
    public TaskResponse find(@PathVariable long id) {
        return TaskResponse.from(service.findById(id));
    }

    @PostMapping                                              // 201 + Location, 400, 409
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody TaskRequest request) {
        Task saved = service.create(request.title());
        return ResponseEntity.created(URI.create("/api/tasks/" + saved.getId()))
                .body(TaskResponse.from(saved));
    }

    @PatchMapping("/{id}/completed")                          // 200, 400 or 404
    public TaskResponse updateCompleted(@PathVariable long id,
                                        @Valid @RequestBody CompletionRequest request) {
        return TaskResponse.from(service.updateCompleted(id, request.completed()));
    }

    @DeleteMapping("/{id}")                                   // 204 or 404
    public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
