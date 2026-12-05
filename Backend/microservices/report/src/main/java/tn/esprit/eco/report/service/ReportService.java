package tn.esprit.eco.report.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.eco.report.dto.ReportRequest;
import tn.esprit.eco.report.dto.ReportResponse;
import tn.esprit.eco.report.entity.Report;
import tn.esprit.eco.report.entity.ReportCategory;
import tn.esprit.eco.report.entity.ReportStatus;
import tn.esprit.eco.report.exception.ResourceNotFoundException;
import tn.esprit.eco.report.repository.ReportRepository;

import java.util.List;

/**
 * Business logic for managing environmental incident reports.
 */
@Service
@Transactional
public class ReportService {

    private final ReportRepository reportRepository;

    public ReportService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> getAllReports(ReportStatus status, ReportCategory category, String search) {
        List<Report> reports;
        if (status != null) {
            reports = reportRepository.findByStatus(status);
        } else if (category != null) {
            reports = reportRepository.findByCategory(category);
        } else if (search != null && !search.isBlank()) {
            reports = reportRepository.findByTitleContainingIgnoreCase(search.trim());
        } else {
            reports = reportRepository.findAll();
        }
        return reports.stream().map(ReportResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public ReportResponse getReportById(Long id) {
        return ReportResponse.fromEntity(findOrThrow(id));
    }

    public ReportResponse createReport(ReportRequest request) {
        Report report = new Report();
        applyRequest(report, request);
        if (report.getStatus() == null) {
            report.setStatus(ReportStatus.PENDING);
        }
        return ReportResponse.fromEntity(reportRepository.save(report));
    }

    public ReportResponse updateReport(Long id, ReportRequest request) {
        Report report = findOrThrow(id);
        applyRequest(report, request);
        return ReportResponse.fromEntity(reportRepository.save(report));
    }

    public ReportResponse updateReportStatus(Long id, ReportStatus status) {
        Report report = findOrThrow(id);
        report.setStatus(status);
        return ReportResponse.fromEntity(reportRepository.save(report));
    }

    public void deleteReport(Long id) {
        Report report = findOrThrow(id);
        reportRepository.delete(report);
    }

    private Report findOrThrow(Long id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + id));
    }

    private void applyRequest(Report report, ReportRequest request) {
        report.setTitle(request.getTitle().trim());
        report.setDescription(request.getDescription().trim());
        report.setCategory(request.getCategory());
        if (request.getStatus() != null) {
            report.setStatus(request.getStatus());
        }
        report.setLocation(request.getLocation() != null ? request.getLocation().trim() : null);
        report.setReporterId(request.getReporterId());
    }
}
