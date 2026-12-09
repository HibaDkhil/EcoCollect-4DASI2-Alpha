package tn.esprit.eco.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockJwt;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureWebTestClient
class ApiGatewaySecurityTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ReactiveJwtDecoder jwtDecoder;

    @Test
    void unauthenticatedApiRequestReturns401() {
        webTestClient.get().uri("/api/reports")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void citizenRoleCannotDeleteReportReturns403() {
        webTestClient
                .mutateWith(mockJwt().authorities(new SimpleGrantedAuthority("ROLE_CITIZEN")))
                .delete().uri("/api/reports/1")
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void citizenRoleCannotCreateCampaignReturns403() {
        webTestClient
                .mutateWith(mockJwt().authorities(new SimpleGrantedAuthority("ROLE_CITIZEN")))
                .post().uri("/api/campaigns")
                .exchange()
                .expectStatus().isForbidden();
    }
}
