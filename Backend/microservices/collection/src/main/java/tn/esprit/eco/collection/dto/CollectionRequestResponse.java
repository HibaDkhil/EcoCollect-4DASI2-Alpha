package tn.esprit.eco.collection.dto;

import tn.esprit.eco.collection.entity.CollectionRequest;
import tn.esprit.eco.collection.entity.RequestStatus;

import java.time.LocalDateTime;

public record CollectionRequestResponse(
        Long id,
        Long reportId,
        String citizenId,
        String description,
        Double latitude,
        Double longitude,
        RequestStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static CollectionRequestResponse fromEntity(CollectionRequest r) {
        return new CollectionRequestResponse(r.getId(), r.getReportId(), r.getCitizenId(), r.getDescription(),
                r.getLatitude(), r.getLongitude(), r.getStatus(), r.getCreatedAt(), r.getUpdatedAt());
    }
}
