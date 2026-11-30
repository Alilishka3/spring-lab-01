package kz.iitu.springlab.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Lab 13, tasks 2 and 3. @Async methods run on the executor that Spring Boot builds from
 * spring.task.execution (prefix async-, core 4, max 8, queue 50); @Scheduled jobs run on the scheduler
 * built from spring.task.scheduling (prefix sched-).
 */
@Configuration
@EnableAsync
@EnableScheduling
public class AsyncConfig {
}
