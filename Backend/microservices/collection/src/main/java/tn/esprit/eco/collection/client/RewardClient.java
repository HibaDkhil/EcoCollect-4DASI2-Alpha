package tn.esprit.eco.collection.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * Synchronous OpenFeign client calling the Reward microservice via Eureka ("reward").
 */
@FeignClient(name = "reward")
public interface RewardClient {

    @PostMapping("/api/rewards/award")
    Map<String, Object> awardPoints(@RequestBody Map<String, Object> payload);
}
