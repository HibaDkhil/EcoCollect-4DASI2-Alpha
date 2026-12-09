package tn.esprit.eco.impactanalytics.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.eco.impactanalytics.dto.CampaignStatisticRequest;
import tn.esprit.eco.impactanalytics.dto.CampaignStatisticResponse;
import tn.esprit.eco.impactanalytics.dto.CarbonSavingCalculationRequest;
import tn.esprit.eco.impactanalytics.dto.CarbonSavingResponse;
import tn.esprit.eco.impactanalytics.dto.ImpactEventRequest;
import tn.esprit.eco.impactanalytics.dto.ImpactEventResponse;
import tn.esprit.eco.impactanalytics.dto.ProcessedEventRequest;
import tn.esprit.eco.impactanalytics.dto.WasteStatisticRequest;
import tn.esprit.eco.impactanalytics.dto.WasteStatisticResponse;
import tn.esprit.eco.impactanalytics.service.CampaignStatisticService;
import tn.esprit.eco.impactanalytics.service.CarbonSavingService;
import tn.esprit.eco.impactanalytics.service.ImpactEventService;
import tn.esprit.eco.impactanalytics.service.WasteStatisticService;

@RestController
@Tag(name = "Impact Analytics", description = "Environmental events, waste statistics, CO2 savings, and campaign analytics")
public class ImpactAnalyticsController {
    private final ImpactEventService impactEventService;
    private final WasteStatisticService wasteStatisticService;
    private final CarbonSavingService carbonSavingService;
    private final CampaignStatisticService campaignStatisticService;

    public ImpactAnalyticsController(
            ImpactEventService impactEventService,
            WasteStatisticService wasteStatisticService,
            CarbonSavingService carbonSavingService,
            CampaignStatisticService campaignStatisticService) {
        this.impactEventService = impactEventService;
        this.wasteStatisticService = wasteStatisticService;
        this.carbonSavingService = carbonSavingService;
        this.campaignStatisticService = campaignStatisticService;
    }

    @GetMapping("/hello_impact")
    public String hello() {
        return "Hello World from Impact Analytics Service!";
    }

    @PostMapping("/api/impact/events")
    @Operation(summary = "Ingest an environmental impact event")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Event ingested"),
            @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public ResponseEntity<ImpactEventResponse> ingestEvent(
            @Valid @RequestBody ImpactEventRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(impactEventService.ingest(request));
    }

    @GetMapping("/api/impact/events")
    public Page<ImpactEventResponse> getEvents(
            @RequestParam(required = false) Boolean processed,
            Pageable pageable) {
        return impactEventService.findAll(processed, pageable);
    }

    @GetMapping("/api/impact/events/{id}")
    public ImpactEventResponse getEvent(@PathVariable String id) {
        return impactEventService.findById(id);
    }

    @PatchMapping("/api/impact/events/{id}/processed")
    public ImpactEventResponse updateEventProcessed(
            @PathVariable String id,
            @Valid @RequestBody ProcessedEventRequest request) {
        return impactEventService.updateProcessed(id, request);
    }

    @PostMapping("/api/impact/waste-statistics")
    public WasteStatisticResponse recordWasteStatistic(
            @Valid @RequestBody WasteStatisticRequest request) {
        return wasteStatisticService.record(request);
    }

    @GetMapping("/api/impact/waste-statistics")
    public Page<WasteStatisticResponse> getWasteStatistics(Pageable pageable) {
        return wasteStatisticService.findAll(pageable);
    }

    @GetMapping("/api/impact/waste-statistics/{id}")
    public WasteStatisticResponse getWasteStatistic(@PathVariable String id) {
        return wasteStatisticService.findById(id);
    }

    @PostMapping("/api/impact/carbon-savings/calculate")
    public CarbonSavingResponse calculateCarbonSaving(
            @Valid @RequestBody CarbonSavingCalculationRequest request) {
        return carbonSavingService.calculate(request);
    }

    @GetMapping("/api/impact/carbon-savings")
    public Page<CarbonSavingResponse> getCarbonSavings(Pageable pageable) {
        return carbonSavingService.findAll(pageable);
    }

    @GetMapping("/api/impact/carbon-savings/{id}")
    public CarbonSavingResponse getCarbonSaving(@PathVariable String id) {
        return carbonSavingService.findById(id);
    }

    @PostMapping("/api/impact/campaign-statistics")
    public CampaignStatisticResponse recordCampaignStatistic(
            @Valid @RequestBody CampaignStatisticRequest request) {
        return campaignStatisticService.record(request);
    }

    @GetMapping("/api/impact/campaign-statistics")
    public Page<CampaignStatisticResponse> getCampaignStatistics(Pageable pageable) {
        return campaignStatisticService.findAll(pageable);
    }

    @GetMapping("/api/impact/campaign-statistics/{id}")
    public CampaignStatisticResponse getCampaignStatistic(@PathVariable String id) {
        return campaignStatisticService.findById(id);
    }
}
