package tn.esprit.eco.recycling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.eco.recycling.entity.MaterialType;
import tn.esprit.eco.recycling.entity.RecyclingCenter;

import java.util.List;

public interface RecyclingCenterRepository extends JpaRepository<RecyclingCenter, Long> {
    List<RecyclingCenter> findByActiveTrue();
    List<RecyclingCenter> findByCityIgnoreCase(String city);
    List<RecyclingCenter> findByAcceptedMaterialsContaining(MaterialType materialType);
}
