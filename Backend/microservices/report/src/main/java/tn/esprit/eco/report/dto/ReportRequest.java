package tn.esprit.eco.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.esprit.eco.report.entity.ReportCategory;
import tn.esprit.eco.report.entity.ReportStatus;

/**
 * Request payload for creating or updating an environmental report.
 */
@Schema(description = "Report creation or update payload")
public class ReportRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    @Schema(example = "Overflowing recycling bin near Central Park")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    @Schema(example = "Plastic and cardboard bins have been full for 3 days.")
    private String description;

    @NotNull(message = "Category is required")
    @Schema(example = "OVERFLOWING_BIN")
    private ReportCategory category;

    @Schema(example = "PENDING")
    private ReportStatus status;

    @Size(max = 250, message = "Location must not exceed 250 characters")
    @Schema(example = "Avenue Habib Bourguiba, Tunis")
    private String location;

    @Size(max = 120, message = "Reporter ID must not exceed 120 characters")
    @Schema(example = "citizen-42")
    private String reporterId;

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

    public ReportCategory getCategory() {
        return category;
    }

    public void setCategory(ReportCategory category) {
        this.category = category;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getReporterId() {
        return reporterId;
    }

    public void setReporterId(String reporterId) {
        this.reporterId = reporterId;
    }
}
