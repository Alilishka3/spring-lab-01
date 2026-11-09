package kz.iitu.springlab.lab8;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Temporary endpoints for tasks 3.3 and 3.4: each returns the rows and the number of SQL statements. */
@Tag(name = "Lab 8", description = "Repository queries and the N+1 exercise")
@RestController
@RequestMapping("/api/lab8")
public class QueryLabController {

    private final QueryLabService lab;

    public QueryLabController(QueryLabService lab) {
        this.lab = lab;
    }

    @Operation(summary = "Task 3.3: call every derived query and the JPQL query once")
    @GetMapping("/queries")
    public List<QueryLabService.QueryRun> queries() {
        return lab.runQueries();
    }

    @Operation(summary = "Task 3.2: the bulk update archiveOlderThan(year)")
    @PostMapping("/archive")
    public QueryLabService.QueryRun archive(@RequestParam(defaultValue = "1990") int year) {
        return lab.archiveOlderThan(year);
    }

    @Operation(summary = "Task 3.4: N+1 — fetch=false loads authors lazily, fetch=true uses the join fetch")
    @GetMapping("/n-plus-one")
    public QueryLabService.NPlusOneRun nPlusOne(@RequestParam(defaultValue = "false") boolean fetch) {
        return lab.nPlusOne(fetch);
    }
}
