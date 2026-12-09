package tn.esprit.eco.campaign.controller;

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
import tn.esprit.eco.campaign.dto.CampaignRequest;
import tn.esprit.eco.campaign.dto.CampaignResponse;
import tn.esprit.eco.campaign.entity.CampaignStatus;
import tn.esprit.eco.campaign.service.CampaignService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/campaigns")
@Tag(name = "Campaigns", description = "CRUD endpoints for environmental campaigns")
public class CampaignController {

    private final CampaignService campaignService;

    public CampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @GetMapping("/hello")
    @Operation(summary = "Health check greeting", description = "Returns a simple greeting from Campaign Service")
    public String hello() {
        return "Hello World from Campaign Service!";
    }

    @GetMapping
    @Operation(summary = "List all campaigns", description = "Optionally filter campaigns by status or title keyword")
    @ApiResponse(responseCode = "200", description = "List of campaigns returned")
    public ResponseEntity<List<CampaignResponse>> getAll(
            @RequestParam(required = false) CampaignStatus status,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(campaignService.getAllCampaigns(status, search));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a campaign by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Campaign found"),
            @ApiResponse(responseCode = "404", description = "Campaign not found")
    })
    public ResponseEntity<CampaignResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(campaignService.getCampaignById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new campaign")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Campaign created"),
            @ApiResponse(responseCode = "400", description = "Validation or date error")
    })
    public ResponseEntity<CampaignResponse> create(@Valid @RequestBody CampaignRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(campaignService.createCampaign(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing campaign")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Campaign updated"),
            @ApiResponse(responseCode = "400", description = "Validation or date error"),
            @ApiResponse(responseCode = "404", description = "Campaign not found")
    })
    public ResponseEntity<CampaignResponse> update(@PathVariable Long id, @Valid @RequestBody CampaignRequest request) {
        return ResponseEntity.ok(campaignService.updateCampaign(id, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update only the status of a campaign")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Campaign status updated"),
            @ApiResponse(responseCode = "404", description = "Campaign not found")
    })
    public ResponseEntity<CampaignResponse> updateStatus(@PathVariable Long id, @RequestParam CampaignStatus status) {
        return ResponseEntity.ok(campaignService.updateCampaignStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a campaign")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Campaign deleted"),
            @ApiResponse(responseCode = "404", description = "Campaign not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        campaignService.deleteCampaign(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/participate")
    @Operation(summary = "Join/participate in a campaign",
            description = "Calls Reward service via OpenFeign (with fallback) and publishes a RabbitMQ notification event")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Participation recorded"),
            @ApiResponse(responseCode = "400", description = "Campaign is completed or cancelled"),
            @ApiResponse(responseCode = "404", description = "Campaign not found")
    })
    public ResponseEntity<Map<String, Object>> participate(
            @PathVariable Long id,
            @RequestParam(defaultValue = "citizen") String userId) {
        return ResponseEntity.ok(campaignService.participate(id, userId));
    }
}
