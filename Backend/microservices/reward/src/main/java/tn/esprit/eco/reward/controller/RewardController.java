package tn.esprit.eco.reward.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.eco.reward.dto.*;
import tn.esprit.eco.reward.service.RewardService;

import java.util.List;

@RestController
@RequestMapping("/api/rewards")
@Tag(name = "Rewards", description = "Eco-points, badges, leaderboard, transactions, and reward catalog")
public class RewardController {

    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @GetMapping("/hello")
    @Operation(summary = "Health check greeting")
    public String hello() {
        return "Hello world reward microservice";
    }

    @GetMapping("/leaderboard")
    @Operation(summary = "Get eco-points leaderboard sorted by points descending")
    @ApiResponse(responseCode = "200", description = "Leaderboard returned")
    public ResponseEntity<List<RewardProfileResponse>> getLeaderboard() {
        return ResponseEntity.ok(rewardService.getLeaderboard());
    }

    @GetMapping("/profiles/{userId}")
    @Operation(summary = "Get reward profile by user ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile found"),
            @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    public ResponseEntity<RewardProfileResponse> getProfile(@PathVariable String userId) {
        return ResponseEntity.ok(rewardService.getProfile(userId));
    }

    @PostMapping("/award")
    @Operation(summary = "Award eco-points to a citizen (creates profile if absent)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Points awarded"),
            @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public ResponseEntity<RewardProfileResponse> awardPoints(@Valid @RequestBody AwardPointsRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rewardService.awardPoints(request));
    }

    @PostMapping("/redeem")
    @Operation(summary = "Redeem a catalog reward using eco-points")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reward redeemed"),
            @ApiResponse(responseCode = "404", description = "Profile or catalog item not found"),
            @ApiResponse(responseCode = "409", description = "Insufficient eco-points")
    })
    public ResponseEntity<RewardProfileResponse> redeemReward(@Valid @RequestBody RedeemRewardRequest request) {
        return ResponseEntity.ok(rewardService.redeemReward(request));
    }

    @GetMapping("/transactions")
    @Operation(summary = "List eco-point transactions, optionally filtered by userId")
    public ResponseEntity<List<RewardTransactionResponse>> getTransactions(
            @RequestParam(required = false) String userId) {
        return ResponseEntity.ok(rewardService.getTransactions(userId));
    }

    @GetMapping("/catalog")
    @Operation(summary = "List reward catalog items")
    public ResponseEntity<List<CatalogItemResponse>> getCatalog(
            @RequestParam(required = false) Boolean activeOnly) {
        return ResponseEntity.ok(rewardService.getCatalog(activeOnly));
    }

    @PostMapping("/catalog")
    @Operation(summary = "Create a reward catalog item")
    @ApiResponse(responseCode = "201", description = "Catalog item created")
    public ResponseEntity<CatalogItemResponse> createCatalogItem(@Valid @RequestBody CatalogItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rewardService.createCatalogItem(request));
    }

    @PutMapping("/catalog/{id}")
    @Operation(summary = "Update a reward catalog item")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Catalog item updated"),
            @ApiResponse(responseCode = "404", description = "Catalog item not found")
    })
    public ResponseEntity<CatalogItemResponse> updateCatalogItem(
            @PathVariable Long id,
            @Valid @RequestBody CatalogItemRequest request) {
        return ResponseEntity.ok(rewardService.updateCatalogItem(id, request));
    }

    @DeleteMapping("/catalog/{id}")
    @Operation(summary = "Delete a reward catalog item")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Catalog item deleted"),
            @ApiResponse(responseCode = "404", description = "Catalog item not found")
    })
    public ResponseEntity<Void> deleteCatalogItem(@PathVariable Long id) {
        rewardService.deleteCatalogItem(id);
        return ResponseEntity.noContent().build();
    }
}
