package tn.esprit.eco.impactanalytics.dto;

import java.time.Instant;

public record ImpactEventResponse(
        String id,
        String eventId,
        String eventType,
        String sourceService,
        Instant occurredAt,
        Object payload,
        boolean processed
) {
}
