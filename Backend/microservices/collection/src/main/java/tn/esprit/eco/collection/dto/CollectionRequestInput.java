package tn.esprit.eco.collection.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Payload to create or update a collection request")
public record CollectionRequestInput(
        @NotBlank(message = "Citizen ID is required")
        @Size(max = 120, message = "Citizen ID must not exceed 120 characters")
        @Schema(example = "citizen-42")
        String citizenId,

        @Schema(description = "Optional id of the validated report (Report service)", example = "1")
        Long reportId,

        @NotBlank(message = "Description is required")
        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        @Schema(example = "Bulky waste in front of building 12")
        String description,

        @DecimalMin(value = "-90", message = "Latitude must be between -90 and 90")
        @DecimalMax(value = "90", message = "Latitude must be between -90 and 90")
        @Schema(example = "36.8065")
        Double latitude,

        @DecimalMin(value = "-180", message = "Longitude must be between -180 and 180")
        @DecimalMax(value = "180", message = "Longitude must be between -180 and 180")
        @Schema(example = "10.1815")
        Double longitude) {
}
