package tn.esprit.eco.reward.dto;

import tn.esprit.eco.reward.entity.RewardCatalogItem;

import java.time.LocalDateTime;

public record CatalogItemResponse(
        Long id,
        String title,
        String description,
        Integer pointsCost,
        Boolean active,
        LocalDateTime createdAt
) {
    public static CatalogItemResponse fromEntity(RewardCatalogItem item) {
        return new CatalogItemResponse(
                item.getId(),
                item.getTitle(),
                item.getDescription(),
                item.getPointsCost(),
                item.getActive(),
                item.getCreatedAt()
        );
    }
}
