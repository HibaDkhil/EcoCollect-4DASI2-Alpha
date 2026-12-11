package tn.esprit.eco.report.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(title = "EcoCollect Report Service API", version = "2.0", description = "Environmental incident reporting endpoints"),
        servers = @Server(url = "/", description = "Default / API Gateway")
)
public class OpenApiConfig {
}
