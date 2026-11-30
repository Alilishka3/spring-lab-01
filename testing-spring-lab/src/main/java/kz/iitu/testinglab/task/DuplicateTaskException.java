package kz.iitu.testinglab.task;

/** Service-layer rule: two open tasks may not share a title. The controller maps it to 409. */
public class DuplicateTaskException extends RuntimeException {

    public DuplicateTaskException(String title) {
        super("An open task with the title '" + title + "' already exists");
    }
}
