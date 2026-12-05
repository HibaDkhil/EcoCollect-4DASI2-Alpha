package tn.esprit.eco.report.dto;

import tn.esprit.eco.report.entity.Report;
import tn.esprit.eco.report.entity.ReportCategory;
import tn.esprit.eco.report.entity.ReportStatus;

import java.time.LocalDateTime;

/**
 * Response DTO returned by Report endpoints.
 */
public class ReportResponse {

    private Long id;
    private String title;
    private String description;
    private ReportCategory category;
    private ReportStatus status;
    private String location;
    private String reporterId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ReportResponse fromEntity(Report report) {
        ReportResponse response = new ReportResponse();
        response.id = report.getId();
        response.title = report.getTitle();
        response.description = report.getDescription();
        response.category = report.getCategory();
        response.status = report.getStatus();
        response.location = report.getLocation();
        response.reporterId = report.getReporterId();
        response.createdAt = report.getCreatedAt();
        response.updatedAt = report.getUpdatedAt();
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

    public ReportCategory getCategory() {
        return category;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public String getLocation() {
        return location;
    }

    public String getReporterId() {
        return reporterId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
