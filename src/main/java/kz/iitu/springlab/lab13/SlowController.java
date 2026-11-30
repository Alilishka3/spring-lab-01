package kz.iitu.springlab.lab13;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Lab 13, task 4. An endpoint that does nothing but wait 300 ms (variant 1), so the measurement shows
 * only the effect of the threads. It exists only in the perf profile, and only there is it permitted
 * without authentication (see InvoiceSecurityConfiguration), so the merged code has no public /api/slow.
 */
@RestController
@Profile("perf")
class SlowController {

    static final long DELAY_MS = 300;

    @GetMapping("/api/slow")
    Map<String, Object> slow() throws InterruptedException {
        Thread.sleep(DELAY_MS);
        return Map.of("ok", true,
                "thread", Thread.currentThread().toString());
    }
}
