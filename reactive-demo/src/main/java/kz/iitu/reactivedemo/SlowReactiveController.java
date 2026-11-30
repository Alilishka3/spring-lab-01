package kz.iitu.reactivedemo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Map;

/**
 * Lab 13, task 5. The same 300 ms wait (variant 1) in three shapes:
 * /slow      Mono.delay: a timer, no thread waits;
 * /blocking  Thread.sleep on the event loop: the mistake;
 * /fixed     the same sleep moved to Schedulers.boundedElastic().
 */
@RestController
class SlowReactiveController {

    static final Duration DELAY = Duration.ofMillis(300);

    @GetMapping("/slow")
    Mono<Map<String, Object>> slow() {
        return Mono.delay(DELAY)                                          // no thread waits
                .map(t -> Map.of("ok", true,
                        "thread", Thread.currentThread().getName()));
    }

    @GetMapping("/blocking")                                             // the mistake
    Mono<Map<String, Object>> blocking() throws InterruptedException {
        Thread.sleep(DELAY);                                             // blocks the event loop
        return Mono.just(Map.of("ok", true,
                "thread", Thread.currentThread().getName()));
    }

    @GetMapping("/fixed")                                                // the sleep stays, off the event loop
    Mono<Map<String, Object>> fixed() {
        return Mono.fromCallable(() -> {
                    Thread.sleep(DELAY);
                    return Map.<String, Object>of("ok", true,
                            "thread", Thread.currentThread().getName());
                })
                .subscribeOn(Schedulers.boundedElastic());
    }
}
