package tn.esprit.eco.impactanalytics.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ImpactAnalyticsConfig {
    @Bean
    public Clock impactAnalyticsClock() {
        return Clock.systemUTC();
    }
}
