package tn.esprit.eco.impactanalytics.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CarbonSavingCalculationRequest(
        @NotBlank String material,
        @NotNull @DecimalMin("0.0") Double recycledWeight,
        @NotNull @DecimalMin("0.0") Double emissionFactor,
        @NotBlank
        @Schema(description = "Citation or URL for the documented environmental emission-factor source")
        String emissionFactorSource
) {
}
