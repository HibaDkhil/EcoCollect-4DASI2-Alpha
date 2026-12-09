package tn.esprit.eco.impactanalytics.dto;

public record CampaignStatisticResponse(
        String id,
        Long campaignId,
        Integer participantsCount,
        Integer completedActivities,
        String location,
        String period
) {
}
