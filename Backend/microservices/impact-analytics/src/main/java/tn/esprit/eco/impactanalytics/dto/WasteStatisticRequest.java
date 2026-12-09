package tn.esprit.eco.impactanalytics.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record WasteStatisticRequest(
        @NotBlank String location,
        @NotBlank String material,
        @NotNull @DecimalMin("0.0") Double collectedWeight,
        @NotNull @DecimalMin("0.0") Double recycledWeight,
        @NotBlank String period
) {
}
