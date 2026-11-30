package kz.iitu.testinglab.task;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class TaskService {

    static final int MAX_PAGE_SIZE = 100;
    static final Set<String> SORTABLE = Set.of("id", "title", "completed", "createdAt");

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {          // constructor injection
        this.repository = repository;
    }

    @Transactional
    public Task create(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be blank");
        }
        String clean = title.trim();
        if (repository.existsByTitleIgnoreCaseAndCompletedFalse(clean)) {
            throw new DuplicateTaskException(clean);
        }
        return repository.save(new Task(clean));
    }

    public Task findById(long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public List<Task> findAll() {
        return repository.findAll(Sort.by("id"));
    }

    /** Additional challenge: one page of tasks, sorted by an allowed property. */
    public Page<Task> findPage(int page, int size, String sortBy, String direction) {
        if (page < 0) {
            throw new IllegalArgumentException("page must be 0 or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (!SORTABLE.contains(sortBy)) {
            throw new IllegalArgumentException("cannot sort by '" + sortBy + "'");
        }
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return repository.findAll(PageRequest.of(page, size, Sort.by(dir, sortBy)));
    }

    @Transactional
    public Task updateCompleted(long id, boolean completed) {
        Task task = findById(id);
        if (task.isCompleted() == completed) {
            return task;                                      // nothing changes, no write
        }
        task.setCompleted(completed);
        return repository.save(task);
    }

    @Transactional
    public void delete(long id) {
        if (!repository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
