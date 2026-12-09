package tn.esprit.eco.reward.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.eco.reward.entity.RewardProfile;

import java.util.List;
import java.util.Optional;

public interface RewardProfileRepository extends JpaRepository<RewardProfile, Long> {
    Optional<RewardProfile> findByUserId(String userId);
    List<RewardProfile> findAllByOrderByTotalPointsDesc();
}
