package tn.esprit.eco.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureWebTestClient
class ApiGatewayAccessTest {
    @Autowired
    private WebTestClient webTestClient;

    @Test
    void publicRequestsReachRouting() {
        // No backend is registered in this context: 503 proves authentication did not block routing.
        webTestClient.get().uri("/api/reports/hello")
                .exchange().expectStatus().isEqualTo(503);
        webTestClient.delete().uri("/api/reports/1")
                .exchange().expectStatus().isEqualTo(503);
        webTestClient.post().uri("/api/campaigns")
                .exchange().expectStatus().isEqualTo(503);
    }

    @Test
    void frontendCorsPreflightIsAllowed() {
        webTestClient.options().uri("/api/reports")
                .header("Origin", "http://localhost:4200")
                .header("Access-Control-Request-Method", "POST")
                .exchange().expectStatus().isOk()
                .expectHeader().valueEquals("Access-Control-Allow-Origin", "http://localhost:4200");
    }
}
