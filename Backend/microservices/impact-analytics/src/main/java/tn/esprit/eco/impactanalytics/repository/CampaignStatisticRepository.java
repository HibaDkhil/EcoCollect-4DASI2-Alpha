package tn.esprit.eco.impactanalytics.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.eco.impactanalytics.entity.CampaignStatistic;

import java.util.Optional;

public interface CampaignStatisticRepository extends MongoRepository<CampaignStatistic, String> {
    Optional<CampaignStatistic> findByCampaignIdAndLocationAndPeriod(
            Long campaignId, String location, String period);
}
