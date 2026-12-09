package tn.esprit.eco.recycling.dto;

import tn.esprit.eco.recycling.entity.MaterialType;
import tn.esprit.eco.recycling.entity.RecyclingRecord;

import java.time.LocalDateTime;

public record RecyclingRecordResponse(
        Long id,
        Long centerId,
        String centerName,
        String citizenId,
        MaterialType materialType,
        Double weightKg,
        Integer pointsEarned,
        LocalDateTime recycledAt
) {
    public static RecyclingRecordResponse fromEntity(RecyclingRecord record) {
        return new RecyclingRecordResponse(
                record.getId(),
                record.getCenter().getId(),
                record.getCenter().getName(),
                record.getCitizenId(),
                record.getMaterialType(),
                record.getWeightKg(),
                record.getPointsEarned(),
                record.getRecycledAt()
        );
    }
}
