package tn.esprit.eco.recycling.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import tn.esprit.eco.recycling.entity.MaterialType;

@Schema(description = "Request payload to record a recycled waste drop-off")
public record RecyclingRecordRequest(
        @NotNull(message = "Center ID is required")
        @Schema(example = "1")
        Long centerId,

        @NotBlank(message = "Citizen ID is required")
        @Size(max = 120, message = "Citizen ID must not exceed 120 characters")
        @Schema(example = "citizen")
        String citizenId,

        @NotNull(message = "Material type is required")
        @Schema(example = "PLASTIC")
        MaterialType materialType,

        @NotNull(message = "Weight in kg is required")
        @Positive(message = "Weight must be positive")
        @Schema(example = "8.5")
        Double weightKg
) {
}
