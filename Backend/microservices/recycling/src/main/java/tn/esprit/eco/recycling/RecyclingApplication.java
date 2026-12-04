package tn.esprit.eco.recycling;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient

public class RecyclingApplication {

    public static void main(String[] args) {
        SpringApplication.run(RecyclingApplication.class, args);
    }
}
