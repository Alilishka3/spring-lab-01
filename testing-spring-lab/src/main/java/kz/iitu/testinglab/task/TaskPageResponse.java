package kz.iitu.testinglab.task;

import org.springframework.data.domain.Page;

import java.util.List;

/** Stable JSON for a page: the content and the page metadata. */
public record TaskPageResponse(List<TaskResponse> content, int page, int size,
                               long totalElements, int totalPages, boolean last) {

    public static TaskPageResponse from(Page<Task> page) {
        return new TaskPageResponse(page.map(TaskResponse::from).getContent(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages(), page.isLast());
    }
}
