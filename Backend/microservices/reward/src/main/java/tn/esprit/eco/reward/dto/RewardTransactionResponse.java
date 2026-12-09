package tn.esprit.eco.reward.dto;

import tn.esprit.eco.reward.entity.RewardTransaction;

import java.time.LocalDateTime;

public record RewardTransactionResponse(
        Long id,
        String userId,
        Integer points,
        String reason,
        String sourceService,
        String referenceId,
        LocalDateTime createdAt
) {
    public static RewardTransactionResponse fromEntity(RewardTransaction tx) {
        return new RewardTransactionResponse(
                tx.getId(),
                tx.getUserId(),
                tx.getPoints(),
                tx.getReason(),
                tx.getSourceService(),
                tx.getReferenceId(),
                tx.getCreatedAt()
        );
    }
}
