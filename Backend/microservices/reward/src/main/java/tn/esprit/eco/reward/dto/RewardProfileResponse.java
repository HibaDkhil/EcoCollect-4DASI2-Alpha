package tn.esprit.eco.reward.dto;

import tn.esprit.eco.reward.entity.BadgeLevel;
import tn.esprit.eco.reward.entity.RewardProfile;

import java.time.LocalDateTime;

public record RewardProfileResponse(
        Long id,
        String userId,
        String displayName,
        Integer totalPoints,
        BadgeLevel badgeLevel,
        LocalDateTime updatedAt
) {
    public static RewardProfileResponse fromEntity(RewardProfile profile) {
        return new RewardProfileResponse(
                profile.getId(),
                profile.getUserId(),
                profile.getDisplayName(),
                profile.getTotalPoints(),
                profile.getBadgeLevel(),
                profile.getUpdatedAt()
        );
    }
}
