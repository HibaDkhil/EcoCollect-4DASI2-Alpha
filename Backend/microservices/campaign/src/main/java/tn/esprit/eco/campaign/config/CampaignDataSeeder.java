package tn.esprit.eco.campaign.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tn.esprit.eco.campaign.entity.Campaign;
import tn.esprit.eco.campaign.entity.CampaignStatus;
import tn.esprit.eco.campaign.repository.CampaignRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Seeds initial sample campaigns into the in-memory H2 database on startup.
 */
@Configuration
public class CampaignDataSeeder {

    @Bean
    CommandLineRunner seedCampaigns(CampaignRepository campaignRepository) {
        return args -> {
            if (campaignRepository.count() == 0) {
                Campaign c1 = new Campaign();
                c1.setTitle("Beach Cleanup La Marsa");
                c1.setDescription("Community coastal cleanup and plastic sorting initiative.");
                c1.setLocation("La Marsa Beach, Tunis");
                c1.setStartDate(LocalDate.of(2026, 6, 15));
                c1.setEndDate(LocalDate.of(2026, 6, 16));
                c1.setStatus(CampaignStatus.ACTIVE);
                c1.setTargetParticipants(50);
                c1.setOrganizerId("hiba-organizer");

                Campaign c2 = new Campaign();
                c2.setTitle("Campus Recycling Drive");
                c2.setDescription("Collecting paper, electronics, and plastic bottles on campus.");
                c2.setLocation("ESPRIT Campus");
                c2.setStartDate(LocalDate.of(2026, 7, 1));
                c2.setEndDate(LocalDate.of(2026, 7, 3));
                c2.setStatus(CampaignStatus.UPCOMING);
                c2.setTargetParticipants(120);
                c2.setOrganizerId("hiba-organizer");

                campaignRepository.saveAll(List.of(c1, c2));
            }
        };
    }
}
