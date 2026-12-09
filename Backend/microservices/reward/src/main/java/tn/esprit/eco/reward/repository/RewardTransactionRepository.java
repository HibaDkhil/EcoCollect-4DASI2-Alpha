package tn.esprit.eco.reward.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.eco.reward.entity.RewardTransaction;

import java.util.List;

public interface RewardTransactionRepository extends JpaRepository<RewardTransaction, Long> {
    List<RewardTransaction> findByUserIdOrderByCreatedAtDesc(String userId);
    List<RewardTransaction> findAllByOrderByCreatedAtDesc();
}
