package tn.esprit.eco.reward.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(title = "EcoCollect Reward Service API", version = "2.0", description = "Eco-points, badges, leaderboard, and catalog redemptions"),
        servers = @Server(url = "/", description = "Default / API Gateway")
)
public class OpenApiConfig {
}
