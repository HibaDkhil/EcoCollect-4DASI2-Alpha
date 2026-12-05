package tn.esprit.eco.campaign.dto;

import tn.esprit.eco.campaign.entity.Campaign;
import tn.esprit.eco.campaign.entity.CampaignStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO returned by Campaign endpoints.
 */
public class CampaignResponse {

    private Long id;
    private String title;
    private String description;
    private String location;
    private LocalDate startDate;
    private LocalDate endDate;
    private CampaignStatus status;
    private Integer targetParticipants;
    private String organizerId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CampaignResponse fromEntity(Campaign campaign) {
        CampaignResponse response = new CampaignResponse();
        response.id = campaign.getId();
        response.title = campaign.getTitle();
        response.description = campaign.getDescription();
        response.location = campaign.getLocation();
        response.startDate = campaign.getStartDate();
        response.endDate = campaign.getEndDate();
        response.status = campaign.getStatus();
        response.targetParticipants = campaign.getTargetParticipants();
        response.organizerId = campaign.getOrganizerId();
        response.createdAt = campaign.getCreatedAt();
        response.updatedAt = campaign.getUpdatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public CampaignStatus getStatus() {
        return status;
    }

    public Integer getTargetParticipants() {
        return targetParticipants;
    }

    public String getOrganizerId() {
        return organizerId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
