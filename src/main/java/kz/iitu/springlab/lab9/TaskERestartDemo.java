package kz.iitu.springlab.lab9;

import org.springframework.boot.builder.SpringApplicationBuilder;

// Task E: starts the app with the "filedb" profile (file database, no web server).
// Run it several times to see that Flyway does not apply the same migrations again.
public class TaskERestartDemo {

    public static void main(String[] args) {
        new SpringApplicationBuilder(Lab9Application.class)
                .profiles("filedb")
                .run(args);
    }
}
