package tn.esprit.eco.recycling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.eco.recycling.entity.RecyclingRecord;

import java.util.List;

public interface RecyclingRecordRepository extends JpaRepository<RecyclingRecord, Long> {
    List<RecyclingRecord> findByCitizenIdOrderByRecycledAtDesc(String citizenId);
    List<RecyclingRecord> findByCenterIdOrderByRecycledAtDesc(Long centerId);
}
