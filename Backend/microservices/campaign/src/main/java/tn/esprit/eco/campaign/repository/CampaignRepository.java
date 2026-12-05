package tn.esprit.eco.campaign.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.eco.campaign.entity.Campaign;
import tn.esprit.eco.campaign.entity.CampaignStatus;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Campaign} persistence.
 */
@Repository
public interface CampaignRepository extends JpaRepository<Campaign, Long> {

    List<Campaign> findByStatus(CampaignStatus status);

    List<Campaign> findByTitleContainingIgnoreCase(String keyword);
}
