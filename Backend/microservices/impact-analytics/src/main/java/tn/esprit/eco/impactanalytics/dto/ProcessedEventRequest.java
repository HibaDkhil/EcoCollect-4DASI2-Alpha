package tn.esprit.eco.impactanalytics.dto;

import jakarta.validation.constraints.NotNull;

public record ProcessedEventRequest(@NotNull Boolean processed) {
}
