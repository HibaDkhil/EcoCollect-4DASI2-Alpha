package tn.esprit.eco.impactanalytics.dto;

import java.time.Instant;

public record WasteStatisticResponse(
        String id,
        String location,
        String material,
        Double collectedWeight,
        Double recycledWeight,
        String period,
        Instant updatedAt
) {
}
