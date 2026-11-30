package kz.iitu.testinglab.task;

import java.time.LocalDateTime;

/** What the API returns; the entity never leaves the controller. */
public record TaskResponse(Long id, String title, boolean completed, LocalDateTime createdAt) {

    public static TaskResponse from(Task task) {
        return new TaskResponse(task.getId(), task.getTitle(), task.isCompleted(), task.getCreatedAt());
    }
}
