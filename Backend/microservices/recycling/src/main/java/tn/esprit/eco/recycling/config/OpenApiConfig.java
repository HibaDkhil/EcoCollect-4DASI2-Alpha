package tn.esprit.eco.recycling.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(title = "EcoCollect Recycling Service API", version = "2.0", description = "Recycling centers, nearby lookup, and drop-off records"),
        servers = @Server(url = "/", description = "Default / API Gateway")
)
public class OpenApiConfig {
}
