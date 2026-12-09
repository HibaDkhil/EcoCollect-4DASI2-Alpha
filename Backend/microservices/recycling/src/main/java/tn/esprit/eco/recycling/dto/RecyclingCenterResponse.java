package tn.esprit.eco.recycling.dto;

import tn.esprit.eco.recycling.entity.MaterialType;
import tn.esprit.eco.recycling.entity.RecyclingCenter;

import java.time.LocalDateTime;
import java.util.Set;

public record RecyclingCenterResponse(
        Long id,
        String name,
        String address,
        String city,
        Double latitude,
        Double longitude,
        Set<MaterialType> acceptedMaterials,
        Double capacityKg,
        Boolean active,
        String phone,
        Double distanceKm,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static RecyclingCenterResponse fromEntity(RecyclingCenter center) {
        return fromEntity(center, null);
    }

    public static RecyclingCenterResponse fromEntity(RecyclingCenter center, Double distanceKm) {
        return new RecyclingCenterResponse(
                center.getId(),
                center.getName(),
                center.getAddress(),
                center.getCity(),
                center.getLatitude(),
                center.getLongitude(),
                center.getAcceptedMaterials(),
                center.getCapacityKg(),
                center.getActive(),
                center.getPhone(),
                distanceKm,
                center.getCreatedAt(),
                center.getUpdatedAt()
        );
    }
}
