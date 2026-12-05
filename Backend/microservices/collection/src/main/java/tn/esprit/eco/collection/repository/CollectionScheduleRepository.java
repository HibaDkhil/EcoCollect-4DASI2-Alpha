package tn.esprit.eco.collection.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.eco.collection.entity.CollectionSchedule;

import java.util.Optional;

@Repository
public interface CollectionScheduleRepository extends JpaRepository<CollectionSchedule, Long> {

    Optional<CollectionSchedule> findByTaskId(Long taskId);
}
