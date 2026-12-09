package tn.esprit.eco.recycling.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "impact-analytics")
public interface ImpactClient {
    @PostMapping("/api/impact/events")
    Map<String, Object> recordEvent(@RequestBody Map<String, Object> payload);
}
