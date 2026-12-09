package tn.esprit.eco.impactanalytics.dto;

import java.time.Instant;

public record CarbonSavingResponse(
        String id,
        String material,
        Double recycledWeight,
        Double emissionFactor,
        Double co2Saved,
        String emissionFactorSource,
        Instant calculationDate
) {
}
