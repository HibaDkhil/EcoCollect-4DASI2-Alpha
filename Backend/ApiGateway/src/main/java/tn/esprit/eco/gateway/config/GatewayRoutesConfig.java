package tn.esprit.eco.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                // Preserve each service's API paths. lb:// resolves its Eureka instances.
                .route("report", r -> r.path("/api/reports/**")
                        .uri("lb://report"))
                .route("collection", r -> r.path("/api/collections/**")
                        .uri("lb://collection"))
                .route("recycling", r -> r.path("/api/recycling/**", "/api/recycling-centers/**")
                        .uri("lb://recycling"))
                .route("campaign", r -> r.path("/api/campaigns/**")
                        .uri("lb://campaign"))
                .route("reward", r -> r.path("/api/rewards/**")
                        .uri("lb://reward"))
                .route("impact-analytics", r -> r.path("/api/impact/**", "/hello_impact")
                        .uri("lb://impact-analytics"))
                .route("notification", r -> r.path("/api/notifications/**")
                        .uri("lb://notification"))
                // Serve each service's OpenAPI document through the gateway's Swagger UI.
                .route("report-docs", r -> r.path("/v3/api-docs/report")
                        .filters(f -> f.setPath("/v3/api-docs"))
                        .uri("lb://report"))
                .route("collection-docs", r -> r.path("/v3/api-docs/collection")
                        .filters(f -> f.setPath("/v3/api-docs"))
                        .uri("lb://collection"))
                .route("recycling-docs", r -> r.path("/v3/api-docs/recycling")
                        .filters(f -> f.setPath("/v3/api-docs"))
                        .uri("lb://recycling"))
                .route("campaign-docs", r -> r.path("/v3/api-docs/campaign")
                        .filters(f -> f.setPath("/v3/api-docs"))
                        .uri("lb://campaign"))
                .route("reward-docs", r -> r.path("/v3/api-docs/reward")
                        .filters(f -> f.setPath("/v3/api-docs"))
                        .uri("lb://reward"))
                .route("impact-docs", r -> r.path("/v3/api-docs/impact-analytics")
                        .filters(f -> f.setPath("/v3/api-docs"))
                        .uri("lb://impact-analytics"))
                .route("notification-docs", r -> r.path("/v3/api-docs/notification")
                        .filters(f -> f.setPath("/apispec_1.json"))
                        .uri("lb://notification"))
                .build();
    }
}
