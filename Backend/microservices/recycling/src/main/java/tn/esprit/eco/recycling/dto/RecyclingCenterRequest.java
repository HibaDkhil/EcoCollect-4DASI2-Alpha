package tn.esprit.eco.recycling.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import tn.esprit.eco.recycling.entity.MaterialType;

import java.util.Set;

@Schema(description = "Request payload to create or update a recycling center")
public record RecyclingCenterRequest(
        @NotBlank(message = "Center name is required")
        @Size(max = 150, message = "Name must not exceed 150 characters")
        @Schema(example = "Tunis Green Sorting Hub")
        String name,

        @NotBlank(message = "Address is required")
        @Size(max = 250, message = "Address must not exceed 250 characters")
        @Schema(example = "Rue de l'Environnement, Charguia 1")
        String address,

        @NotBlank(message = "City is required")
        @Size(max = 100, message = "City must not exceed 100 characters")
        @Schema(example = "Tunis")
        String city,

        @NotNull(message = "Latitude is required")
        @DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
        @DecimalMax(value = "90.0", message = "Latitude must be <= 90")
        @Schema(example = "36.8392")
        Double latitude,

        @NotNull(message = "Longitude is required")
        @DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
        @DecimalMax(value = "180.0", message = "Longitude must be <= 180")
        @Schema(example = "10.2064")
        Double longitude,

        @NotEmpty(message = "At least one accepted material must be specified")
        @Schema(example = "[\"PLASTIC\", \"PAPER\", \"GLASS\"]")
        Set<MaterialType> acceptedMaterials,

        @NotNull(message = "Capacity is required")
        @Positive(message = "Capacity must be positive")
        @Schema(example = "5000.0")
        Double capacityKg,

        @Schema(example = "true")
        Boolean active,

        @Size(max = 40, message = "Phone must not exceed 40 characters")
        @Schema(example = "+216 71 000 101")
        String phone
) {
}
