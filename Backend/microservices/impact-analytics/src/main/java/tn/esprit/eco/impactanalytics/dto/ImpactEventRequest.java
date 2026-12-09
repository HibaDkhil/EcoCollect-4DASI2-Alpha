package tn.esprit.eco.impactanalytics.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record ImpactEventRequest(
        @NotBlank String eventId,
        @NotBlank String eventType,
        @NotBlank String sourceService,
        @NotNull Instant occurredAt,
        @Schema(description = "Event payload supplied by the producer") Object payload
) {
}
