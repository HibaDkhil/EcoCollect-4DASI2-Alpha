package tn.esprit.eco.impactanalytics.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.eco.impactanalytics.entity.CarbonSaving;

public interface CarbonSavingRepository extends MongoRepository<CarbonSaving, String> {
}
