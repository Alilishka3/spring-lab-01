package kz.iitu.testinglab.task;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Task 7. Spring Framework 7 (Spring Boot 4.1.1) provides RestTestClient, so it is used directly.
 * This test is NOT a mock MVC test: webEnvironment = RANDOM_PORT starts embedded Tomcat on a free port,
 * and RestTestClient sends real HTTP requests over a socket to that running server. The whole context
 * is started (controller, service, repository, H2), so the request passes through every layer.
 */
@Tag("http")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class TaskRestTestClientTest {

    @Autowired
    private RestTestClient client;

    @LocalServerPort
    private int port;

    @Test
    @DisplayName("POST then GET over real HTTP: 201 with Location, then 200 with the same task")
    void createThenReadOverHttp() {
        TaskResponse created = client.post().uri("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"title\":\"Defend lab 12\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().exists("Location")
                .expectBody(TaskResponse.class)
                .returnResult().getResponseBody();

        assertThat(port).isPositive();
        assertThat(created).isNotNull();
        assertThat(created.title()).isEqualTo("Defend lab 12");
        assertThat(created.completed()).isFalse();

        client.get().uri("/api/tasks/{id}", created.id())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(created.id().intValue())
                .jsonPath("$.title").isEqualTo("Defend lab 12")
                .jsonPath("$.completed").isEqualTo(false);
    }

    @Test
    @DisplayName("GET of an unknown id over real HTTP returns 404 problem+json")
    void readMissingOverHttp() {
        client.get().uri("/api/tasks/{id}", 123456)
                .exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.detail").isEqualTo("Task 123456 not found");
    }
}
