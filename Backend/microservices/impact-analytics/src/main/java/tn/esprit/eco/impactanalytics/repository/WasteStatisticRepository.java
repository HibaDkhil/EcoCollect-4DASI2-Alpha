package tn.esprit.eco.impactanalytics.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.eco.impactanalytics.entity.WasteStatistic;

import java.util.Optional;

public interface WasteStatisticRepository extends MongoRepository<WasteStatistic, String> {
    Optional<WasteStatistic> findByLocationAndMaterialAndPeriod(
            String location, String material, String period);
}
