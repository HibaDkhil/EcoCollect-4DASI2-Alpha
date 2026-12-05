package tn.esprit.eco.campaign.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.esprit.eco.campaign.entity.CampaignStatus;

import java.time.LocalDate;

/**
 * Request payload for creating or updating an environmental campaign.
 */
@Schema(description = "Campaign creation or update payload")
public class CampaignRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    @Schema(example = "Beach Cleanup Tunis 2026")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    @Schema(example = "Community coastal cleanup and plastic sorting initiative.")
    private String description;

    @Size(max = 200, message = "Location must not exceed 200 characters")
    @Schema(example = "La Marsa Beach, Tunis")
    private String location;

    @NotNull(message = "Start date is required")
    @Schema(example = "2026-06-15")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    @Schema(example = "2026-06-16")
    private LocalDate endDate;

    @Schema(example = "UPCOMING")
    private CampaignStatus status;

    @Min(value = 1, message = "Target participants must be at least 1")
    @Schema(example = "50")
    private Integer targetParticipants;

    @Size(max = 120, message = "Organizer ID must not exceed 120 characters")
    @Schema(example = "user-123")
    private String organizerId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public CampaignStatus getStatus() {
        return status;
    }

    public void setStatus(CampaignStatus status) {
        this.status = status;
    }

    public Integer getTargetParticipants() {
        return targetParticipants;
    }

    public void setTargetParticipants(Integer targetParticipants) {
        this.targetParticipants = targetParticipants;
    }

    public String getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(String organizerId) {
        this.organizerId = organizerId;
    }
}
