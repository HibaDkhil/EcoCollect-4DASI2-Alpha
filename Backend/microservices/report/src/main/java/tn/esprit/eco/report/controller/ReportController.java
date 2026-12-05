package tn.esprit.eco.report.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.eco.report.dto.ReportRequest;
import tn.esprit.eco.report.dto.ReportResponse;
import tn.esprit.eco.report.entity.ReportCategory;
import tn.esprit.eco.report.entity.ReportStatus;
import tn.esprit.eco.report.service.ReportService;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "CRUD endpoints for environmental incident reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/hello")
    @Operation(summary = "Health check greeting", description = "Returns a simple greeting from Report Microservice")
    public String hello() {
        return "Hello World from Report Microservice!";
    }

    @GetMapping
    @Operation(summary = "List all reports", description = "Optionally filter reports by status, category, or title keyword")
    @ApiResponse(responseCode = "200", description = "List of reports returned")
    public ResponseEntity<List<ReportResponse>> getAll(
            @RequestParam(required = false) ReportStatus status,
            @RequestParam(required = false) ReportCategory category,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(reportService.getAllReports(status, category, search));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a report by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Report found"),
            @ApiResponse(responseCode = "404", description = "Report not found")
    })
    public ResponseEntity<ReportResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(reportService.getReportById(id));
    }

    @PostMapping
    @Operation(summary = "Submit a new environmental report")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Report created"),
            @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public ResponseEntity<ReportResponse> create(@Valid @RequestBody ReportRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reportService.createReport(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing report")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Report updated"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "404", description = "Report not found")
    })
    public ResponseEntity<ReportResponse> update(@PathVariable Long id, @Valid @RequestBody ReportRequest request) {
        return ResponseEntity.ok(reportService.updateReport(id, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update only the status of a report")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Report status updated"),
            @ApiResponse(responseCode = "404", description = "Report not found")
    })
    public ResponseEntity<ReportResponse> updateStatus(@PathVariable Long id, @RequestParam ReportStatus status) {
        return ResponseEntity.ok(reportService.updateReportStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a report")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Report deleted"),
            @ApiResponse(responseCode = "404", description = "Report not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reportService.deleteReport(id);
        return ResponseEntity.noContent().build();
    }
}
