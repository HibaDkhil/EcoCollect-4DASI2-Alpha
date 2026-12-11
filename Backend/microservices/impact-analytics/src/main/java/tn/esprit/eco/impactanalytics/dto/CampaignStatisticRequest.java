package tn.esprit.eco.impactanalytics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record  CampaignStatisticRequest(
        @NotNull @Positive Long campaignId,
        @NotNull @PositiveOrZero Integer participantsCount,
        @NotNull @PositiveOrZero Integer completedActivities,
        @NotBlank String location,
        @NotBlank String period
) {
}
