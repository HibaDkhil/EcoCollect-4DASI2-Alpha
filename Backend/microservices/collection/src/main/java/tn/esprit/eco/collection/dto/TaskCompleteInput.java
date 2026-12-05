package tn.esprit.eco.collection.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Payload to complete a task")
public record TaskCompleteInput(
        @NotNull(message = "Collected weight is required")
        @Positive(message = "Collected weight must be positive")
        @Schema(description = "Collected weight in kg", example = "35.5")
        Double collectedWeight) {
}
