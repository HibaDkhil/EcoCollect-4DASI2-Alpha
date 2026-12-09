package tn.esprit.eco.impactanalytics.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Impact Analytics API",
        version = "1.0",
        description = "Ingest environmental events and manage waste, campaign, and CO2 impact statistics."
))
public class OpenApiConfig {
}
