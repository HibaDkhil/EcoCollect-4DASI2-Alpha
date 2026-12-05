package tn.esprit.eco.collection.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.eco.collection.entity.CollectionRequest;
import tn.esprit.eco.collection.entity.RequestStatus;

import java.util.List;

@Repository
public interface CollectionRequestRepository extends JpaRepository<CollectionRequest, Long> {

    List<CollectionRequest> findByStatus(RequestStatus status);

    List<CollectionRequest> findByCitizenId(String citizenId);

    List<CollectionRequest> findByCitizenIdAndStatus(String citizenId, RequestStatus status);

    boolean existsByReportId(Long reportId);
}
