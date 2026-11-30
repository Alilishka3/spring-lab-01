package kz.iitu.testinglab.task;

/** The clear not-found result of the service: the controller turns it into 404. */
public class TaskNotFoundException extends RuntimeException {

    private final long taskId;

    public TaskNotFoundException(long taskId) {
        super("Task " + taskId + " not found");
        this.taskId = taskId;
    }

    public long getTaskId() { return taskId; }
}
