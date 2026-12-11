package tn.esprit.eco.collection.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(title = "EcoCollect Collection Service API", version = "2.0", description = "Waste collection requests, tasks, and schedules"),
        servers = @Server(url = "/", description = "Default / API Gateway")
)
public class OpenApiConfig {
}
