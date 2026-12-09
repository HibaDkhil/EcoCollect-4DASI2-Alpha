package tn.esprit.eco.reward.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request to redeem a catalog reward item")
public record RedeemRewardRequest(
        @NotBlank(message = "User ID is required")
        @Schema(example = "citizen")
        String userId,

        @NotNull(message = "Catalog item ID is required")
        @Schema(example = "1")
        Long catalogItemId
) {
}
