package tn.esprit.eco.recycling.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.eco.recycling.dto.RecyclingCenterRequest;
import tn.esprit.eco.recycling.dto.RecyclingCenterResponse;
import tn.esprit.eco.recycling.dto.RecyclingRecordRequest;
import tn.esprit.eco.recycling.dto.RecyclingRecordResponse;
import tn.esprit.eco.recycling.entity.MaterialType;
import tn.esprit.eco.recycling.service.RecyclingService;

import java.util.List;

@RestController
@Tag(name = "Recycling", description = "Recycling centers, accepted materials, nearby search, and recycling records")
public class RecyclingController {

    private final RecyclingService recyclingService;

    public RecyclingController(RecyclingService recyclingService) {
        this.recyclingService = recyclingService;
    }

    @GetMapping("/api/recycling/hello")
    @Operation(summary = "Health check greeting")
    public String hello() {
        return "Hello from the Recycling microservice";
    }

    @GetMapping({"/api/recycling/centers", "/api/recycling-centers"})
    @Operation(summary = "List recycling centers", description = "Optionally filter by city, accepted material, or active flag")
    @ApiResponse(responseCode = "200", description = "Centers returned")
    public ResponseEntity<List<RecyclingCenterResponse>> getAllCenters(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) MaterialType material,
            @RequestParam(required = false) Boolean activeOnly) {
        return ResponseEntity.ok(recyclingService.getAllCenters(city, material, activeOnly));
    }

    @GetMapping({"/api/recycling/centers/nearby", "/api/recycling-centers/nearby"})
    @Operation(summary = "Find nearby active recycling centers", description = "Used synchronously by Collection service via Eureka")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Nearby centers returned sorted by distance"),
            @ApiResponse(responseCode = "400", description = "Invalid coordinates or radius")
    })
    public ResponseEntity<List<RecyclingCenterResponse>> findNearby(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "25.0") double radiusKm) {
        return ResponseEntity.ok(recyclingService.findNearbyCenters(latitude, longitude, radiusKm));
    }

    @GetMapping({"/api/recycling/centers/{id}", "/api/recycling-centers/{id}"})
    @Operation(summary = "Get a recycling center by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Center found"),
            @ApiResponse(responseCode = "404", description = "Center not found")
    })
    public ResponseEntity<RecyclingCenterResponse> getCenterById(@PathVariable Long id) {
        return ResponseEntity.ok(recyclingService.getCenterById(id));
    }

    @PostMapping({"/api/recycling/centers", "/api/recycling-centers"})
    @Operation(summary = "Create a new recycling center")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Center created"),
            @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public ResponseEntity<RecyclingCenterResponse> createCenter(@Valid @RequestBody RecyclingCenterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recyclingService.createCenter(request));
    }

    @PutMapping({"/api/recycling/centers/{id}", "/api/recycling-centers/{id}"})
    @Operation(summary = "Update an existing recycling center")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Center updated"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "404", description = "Center not found")
    })
    public ResponseEntity<RecyclingCenterResponse> updateCenter(
            @PathVariable Long id,
            @Valid @RequestBody RecyclingCenterRequest request) {
        return ResponseEntity.ok(recyclingService.updateCenter(id, request));
    }

    @PatchMapping({"/api/recycling/centers/{id}/status", "/api/recycling-centers/{id}/status"})
    @Operation(summary = "Activate or deactivate a recycling center")
    public ResponseEntity<RecyclingCenterResponse> updateCenterStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {
        return ResponseEntity.ok(recyclingService.updateCenterStatus(id, active));
    }

    @DeleteMapping({"/api/recycling/centers/{id}", "/api/recycling-centers/{id}"})
    @Operation(summary = "Delete a recycling center")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Center deleted"),
            @ApiResponse(responseCode = "404", description = "Center not found")
    })
    public ResponseEntity<Void> deleteCenter(@PathVariable Long id) {
        recyclingService.deleteCenter(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/recycling/records")
    @Operation(summary = "List recycling drop-off records")
    public ResponseEntity<List<RecyclingRecordResponse>> getRecords(
            @RequestParam(required = false) String citizenId,
            @RequestParam(required = false) Long centerId) {
        return ResponseEntity.ok(recyclingService.getRecords(citizenId, centerId));
    }

    @PostMapping("/api/recycling/records")
    @Operation(summary = "Record a recycling drop-off", description = "Validates accepted materials, computes eco-points, and notifies Reward & Impact services")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recycling record created"),
            @ApiResponse(responseCode = "400", description = "Material not accepted or validation error"),
            @ApiResponse(responseCode = "404", description = "Recycling center not found")
    })
    public ResponseEntity<RecyclingRecordResponse> createRecord(@Valid @RequestBody RecyclingRecordRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recyclingService.createRecord(request));
    }
}
