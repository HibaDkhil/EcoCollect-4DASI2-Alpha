package tn.esprit.eco.collection.client;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tn.esprit.eco.collection.exception.ServiceUnavailableException;

import java.util.List;
import java.util.Map;

/**
 * Synchronous REST call to the Recycling service (resolved through Eureka as "recycling").
 * Contract from the architecture diagram: GET /api/recycling/centers/nearby
 */
@Component
public class RecyclingClient {

    private final RestClient restClient;

    public RecyclingClient(RestClient.Builder loadBalancedBuilder) {
        this.restClient = loadBalancedBuilder.clone().baseUrl("http://recycling").build();
    }

    public List<Map<String, Object>> findNearbyCenters(double latitude, double longitude) {
        try {
            List<Map<String, Object>> centers = restClient.get()
                    .uri(uri -> uri.path("/api/recycling/centers/nearby")
                            .queryParam("latitude", latitude)
                            .queryParam("longitude", longitude)
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            return centers == null ? List.of() : centers;
        } catch (RestClientException ex) {
            throw new ServiceUnavailableException("Recycling service is not reachable: " + ex.getMessage());
        }
    }
}
