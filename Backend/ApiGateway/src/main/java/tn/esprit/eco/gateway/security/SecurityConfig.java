package tn.esprit.eco.gateway.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import reactor.core.publisher.Mono;

import java.util.List;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .pathMatchers("/actuator/**", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/webjars/**").permitAll()

                        // Report role restrictions
                        .pathMatchers(HttpMethod.DELETE, "/api/reports/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/api/reports/*/status").hasAnyRole("AGENT", "ADMIN")

                        // Collection role restrictions (agents & admins manage tasks/schedules)
                        .pathMatchers("/api/collections/tasks/**").hasAnyRole("AGENT", "ADMIN")
                        .pathMatchers(HttpMethod.POST, "/api/collections/requests/*/tasks").hasAnyRole("AGENT", "ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/api/collections/requests/*/status").hasAnyRole("AGENT", "ADMIN")

                        // Recycling role restrictions (recyclers & admins manage centers/records)
                        .pathMatchers(HttpMethod.POST, "/api/recycling/**", "/api/recycling-centers/**").hasAnyRole("RECYCLER", "ADMIN")
                        .pathMatchers(HttpMethod.PUT, "/api/recycling/**", "/api/recycling-centers/**").hasAnyRole("RECYCLER", "ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/api/recycling/**", "/api/recycling-centers/**").hasAnyRole("RECYCLER", "ADMIN")
                        .pathMatchers(HttpMethod.DELETE, "/api/recycling/**", "/api/recycling-centers/**").hasAnyRole("RECYCLER", "ADMIN")

                        // Campaign role restrictions (citizens can participate; organizers/admins manage campaigns)
                        .pathMatchers(HttpMethod.POST, "/api/campaigns/*/participate").authenticated()
                        .pathMatchers(HttpMethod.POST, "/api/campaigns/**").hasAnyRole("ORGANIZER", "ADMIN")
                        .pathMatchers(HttpMethod.PUT, "/api/campaigns/**").hasAnyRole("ORGANIZER", "ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/api/campaigns/**").hasAnyRole("ORGANIZER", "ADMIN")
                        .pathMatchers(HttpMethod.DELETE, "/api/campaigns/**").hasAnyRole("ORGANIZER", "ADMIN")

                        // Reward role restrictions
                        .pathMatchers(HttpMethod.POST, "/api/rewards/award", "/api/rewards/catalog/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.PUT, "/api/rewards/catalog/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.DELETE, "/api/rewards/catalog/**").hasRole("ADMIN")

                        // Impact analytics write operations
                        .pathMatchers(HttpMethod.POST, "/api/impact/**").hasAnyRole("AGENT", "ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/api/impact/**").hasAnyRole("AGENT", "ADMIN")

                        // All remaining API calls require a valid Keycloak JWT
                        .pathMatchers("/api/**").authenticated()
                        .anyExchange().permitAll()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                )
                .build();
    }

    @Bean
    public Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRoleConverter());
        return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200", "http://localhost", "http://localhost:80"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
