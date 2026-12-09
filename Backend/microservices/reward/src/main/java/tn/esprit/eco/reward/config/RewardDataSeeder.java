package tn.esprit.eco.reward.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.esprit.eco.reward.entity.RewardCatalogItem;
import tn.esprit.eco.reward.entity.RewardProfile;
import tn.esprit.eco.reward.repository.RewardCatalogItemRepository;
import tn.esprit.eco.reward.repository.RewardProfileRepository;

import java.util.List;

@Component
public class RewardDataSeeder implements CommandLineRunner {

    private final RewardProfileRepository profileRepository;
    private final RewardCatalogItemRepository catalogRepository;

    public RewardDataSeeder(RewardProfileRepository profileRepository, RewardCatalogItemRepository catalogRepository) {
        this.profileRepository = profileRepository;
        this.catalogRepository = catalogRepository;
    }

    @Override
    public void run(String... args) {
        if (profileRepository.count() == 0) {
            RewardProfile p1 = new RewardProfile();
            p1.setUserId("citizen");
            p1.setDisplayName("Citizen Demo");
            p1.setTotalPoints(140);

            RewardProfile p2 = new RewardProfile();
            p2.setUserId("organizer");
            p2.setDisplayName("Campaign Organizer");
            p2.setTotalPoints(560);

            profileRepository.saveAll(List.of(p1, p2));
        }
        if (catalogRepository.count() == 0) {
            catalogRepository.saveAll(List.of(
                    buildItem("Reusable Organic Tote Bag", "Eco-friendly shopping tote made from organic cotton", 100),
                    buildItem("Public Transport Green Pass", "5-ride green transit pass across Greater Tunis", 250),
                    buildItem("Plant a Tree in Your Name", "Municipality plants an olive or pine tree with GPS tag", 500)
            ));
        }
    }

    private RewardCatalogItem buildItem(String title, String description, int cost) {
        RewardCatalogItem item = new RewardCatalogItem();
        item.setTitle(title);
        item.setDescription(description);
        item.setPointsCost(cost);
        item.setActive(true);
        return item;
    }
}
