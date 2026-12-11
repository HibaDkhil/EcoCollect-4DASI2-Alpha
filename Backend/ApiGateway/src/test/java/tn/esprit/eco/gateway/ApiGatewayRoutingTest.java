package tn.esprit.eco.gateway;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.cloud.loadbalancer.cache.enabled=false"
})
@AutoConfigureWebTestClient
class ApiGatewayRoutingTest {

    private static final HttpServer FIRST = startBackend("instance-1");
    private static final HttpServer SECOND = startBackend("instance-2");

    @Autowired
    private WebTestClient webTestClient;

    @DynamicPropertySource
    static void discoveryInstances(DynamicPropertyRegistry registry) {
        for (String service : new String[]{"report", "collection", "recycling", "campaign",
                "reward", "impact-analytics", "notification"}) {
            registry.add("spring.cloud.discovery.client.simple.instances." + service + "[0].uri",
                    () -> "http://127.0.0.1:" + FIRST.getAddress().getPort());
        }
        registry.add("spring.cloud.discovery.client.simple.instances.report[1].uri",
                () -> "http://127.0.0.1:" + SECOND.getAddress().getPort());
    }

    @AfterAll
    static void stopBackends() {
        FIRST.stop(0);
        SECOND.stop(0);
    }

    @Test
    void apiRoutesPreservePathsAndQueryParameters() {
        for (String path : new String[]{"/api/reports/42?status=OPEN",
                "/api/collections/requests/42", "/api/recycling/centers/42",
                "/api/recycling-centers/42", "/api/campaigns/42",
                "/api/rewards/leaderboard", "/api/impact/events",
                "/api/notifications/42", "/hello_impact"}) {
            String response = webTestClient
                    .get().uri(path).exchange().expectStatus().isOk()
                    .expectBody(String.class).returnResult().getResponseBody();
            assertEquals(path, response.substring(response.indexOf('|') + 1));
        }
    }

    @Test
    void reportRequestsUseBothDiscoveredInstances() {
        Set<String> responses = new HashSet<>();
        for (int i = 0; i < 2; i++) {
            responses.add(webTestClient
                    .get().uri("/api/reports").exchange().expectStatus().isOk()
                    .expectBody(String.class).returnResult().getResponseBody());
        }
        assertEquals(Set.of("instance-1|/api/reports", "instance-2|/api/reports"), responses);
    }

    @Test
    void swaggerDocumentsUseTheUpstreamDocumentPath() {
        for (String service : new String[]{"report", "collection", "recycling", "campaign",
                "reward", "impact-analytics", "notification"}) {
            String response = webTestClient.get().uri("/v3/api-docs/" + service)
                    .exchange().expectStatus().isOk()
                    .expectBody(String.class).returnResult().getResponseBody();
            assertEquals("notification".equals(service) ? "/apispec_1.json" : "/v3/api-docs",
                    response.substring(response.indexOf('|') + 1));
        }
    }

    @Test
    void serviceNameAliasesAreNotExposed() {
        webTestClient.get().uri("/report/api/reports")
                .exchange().expectStatus().isNotFound();
    }

    private static HttpServer startBackend(String name) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/", exchange -> {
                byte[] body = (name + "|" + exchange.getRequestURI()).getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
                exchange.sendResponseHeaders(200, body.length);
                try (var output = exchange.getResponseBody()) {
                    output.write(body);
                }
            });
            server.start();
            return server;
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }
}
