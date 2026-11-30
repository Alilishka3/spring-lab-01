# Lab 13 evidence

Altai Ali, IT1-2409IS, variant 1: `BookService.byId` with Caffeine, loan confirmation e-mail,
overdue report with fixedDelay 30 s, load test 300 ms delay, Tomcat pool 20, concurrency 200.

Machine: Intel Core i5-12500H, 16 logical processors, Windows 11, JDK 25, Spring Boot 4.1.1.
Load generator: oha 1.17.0. Every measured run: warm-up `oha -n 500 -c 50` (discarded),
then `oha -n 2000 -c 200`. Raw oha JSON: `lab13/results/*.json`; script: `lab13/measure.ps1`.

## Ceiling computed before the measurement (Little's law)

Throughput = threads in service / time each request holds a thread.

* MVC, platform threads: 20 threads / 0.300 s = **66.7 req/s**. With 200 requests in flight,
  Little's law gives the mean time in the system W = L / throughput = 200 / 66.7 = **3.0 s**.
* MVC, virtual threads, and WebFlux with Mono.delay: no pool limit, so the limit is the
  concurrency of the client: 200 / 0.300 s = **666.7 req/s**, mean latency about 0.3 s.
* WebFlux, Thread.sleep on the event loop: Reactor Netty runs max(4, CPU count) = 16 event-loop
  threads, so 16 / 0.300 s = **53.3 req/s**.
* WebFlux, sleep on boundedElastic: the pool is capped at 10 x CPU = 160 threads, so
  min(200, 160) / 0.300 s = **533 req/s**.

## Results (concurrency 200 in every run, 2000 requests, 0 errors)

| Configuration | Concurrency | req/s | p50, ms | p99, ms | Errors |
|---|---|---|---|---|---|
| MVC, platform threads (pool of 20) | 200 | 65.8 | 3971.8 | 5199.4 | 0 |
| MVC, virtual threads | 200 | 626.5 | 304.1 | 351.3 | 0 |
| WebFlux, Mono.delay | 200 | 620.7 | 303.0 | 452.8 | 0 |
| WebFlux, Thread.sleep on the event loop | 200 | 52.5 | 3321.5 | 19303.9 | 0 |
| WebFlux, sleep on boundedElastic | 200 | 280.9 | 424.4 | 3542.2 | 0 |
| (repeat of the last row, pool already warm) | 200 | 421.9 | 316.4 | 679.1 | 0 |

Thread field of one response in each configuration:

* platform: `Thread[#61,http-nio-8080-exec-2,5,main]`
* virtual: `VirtualThread[#73,tomcat-handler-1]/runnable@ForkJoinPool-1-worker-1`
* Mono.delay: `parallel-2` (the timer thread that completes the Mono; nobody waited)
* blocking: `reactor-http-nio-14` (an event-loop thread)
* boundedElastic: `boundedElastic-1`

## Explanation

1. With 20 platform threads each held for 300 ms, Little's law caps the server at 66.7 req/s, and
   the measured 65.8 req/s is 98.7 % of that ceiling; the mean latency of 2.90 s also matches the
   predicted 200 / 66.7 = 3.0 s, because 180 of the 200 requests are always waiting in the queue.
2. The median (3.97 s) is higher than that mean, which surprised me: the first 20 requests of the run
   and the last ones, when fewer than 200 remain, are served almost at once, so the distribution is
   skewed and only the mean, not the median, follows Little's law directly.
3. Virtual threads remove the pool from the equation, so the limit becomes the 200 concurrent
   requests: 200 / 0.3 s = 666.7 req/s predicted, 626.5 req/s measured (94 %) with p50 = 304 ms,
   which is the sleep itself plus about 4 ms of overhead; WebFlux with Mono.delay reaches the same
   620.7 req/s for the same reason, with no thread waiting at all.
4. Thread.sleep on the event loop turns 16 event-loop threads into a pool of 16, so the prediction is
   16 / 0.3 = 53.3 req/s and the measurement is 52.5 req/s; the p99 of 19.3 s appears because each
   connection is pinned to one event loop, and loops that got more connections starve their clients.
5. boundedElastic recovered only part of the throughput (280.9 req/s first, 421.9 req/s when warm,
   against a ceiling of 533 req/s): its 160 threads are still threads that sleep, the warm-up at
   concurrency 50 created only about 50 of them so the rest were created during the measured run,
   and each task is queued on one worker instead of being stolen by an idle one, so part of the
   200 requests waits behind busy workers.

## Which option for the catalogue

Virtual threads. They gave the same throughput as WebFlux (626.5 vs 620.7 req/s) with one property
and no change to the code: the catalogue stays Spring MVC with blocking JPA, Thymeleaf pages and the
existing security filter chains, and its real waits are JDBC calls, which have no non-blocking
driver in this project. WebFlux would require R2DBC instead of JPA and a rewrite of every
controller, and a single blocking call left in it collapses throughput as the /blocking row shows.
With virtual threads the next limit is the database: if /api/slow queried PostgreSQL, the Hikari pool
(10 connections by default) would cap it at 10 / query time.
