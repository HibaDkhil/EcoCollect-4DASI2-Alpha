package com.example.eureka;

import com.netflix.discovery.shared.Application;
import com.netflix.eureka.EurekaServerContext;
import com.netflix.eureka.EurekaServerContextHolder;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.binder.MeterBinder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Eureka does not export its registry size as a metric by default.
 * This gauge (eureka_registry_instances in Prometheus) counts the instances currently registered.
 */
@Configuration
public class EurekaMetricsConfig {

    @Bean
    MeterBinder eurekaRegistryMetrics() {
        return registry -> Gauge.builder("eureka.registry.instances", () -> {
                    EurekaServerContext ctx = EurekaServerContextHolder.getInstance().getServerContext();
                    if (ctx == null) {
                        return 0;
                    }
                    return ctx.getRegistry().getApplications().getRegisteredApplications().stream()
                            .mapToInt(Application::size)
                            .sum();
                })
                .description("Number of service instances currently registered in Eureka")
                .register(registry);
    }
}
