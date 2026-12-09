package tn.esprit.eco.reward.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.eco.reward.entity.RewardCatalogItem;

import java.util.List;

public interface RewardCatalogItemRepository extends JpaRepository<RewardCatalogItem, Long> {
    List<RewardCatalogItem> findByActiveTrueOrderByPointsCostAsc();
}
