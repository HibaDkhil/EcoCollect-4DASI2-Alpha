package tn.esprit.eco.impactanalytics.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.eco.impactanalytics.entity.ImpactEvent;

import java.util.Optional;

public interface ImpactEventRepository extends MongoRepository<ImpactEvent, String> {
    Optional<ImpactEvent> findByEventId(String eventId);
    Page<ImpactEvent> findByProcessed(boolean processed, Pageable pageable);
}
