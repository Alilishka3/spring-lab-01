package kz.iitu.testinglab.task;

import jakarta.validation.constraints.NotNull;

/** Body of PATCH /api/tasks/{id}/completed. */
public record CompletionRequest(@NotNull(message = "completed is required") Boolean completed) { }
