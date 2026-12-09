package tn.esprit.eco.reward.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Request to award eco-points to a citizen")
public record AwardPointsRequest(
        @NotBlank(message = "User ID is required")
        @Size(max = 120)
        @Schema(example = "citizen")
        String userId,

        @Size(max = 120)
        @Schema(example = "Citizen Demo")
        String displayName,

        @NotNull(message = "Points are required")
        @Min(value = 1, message = "Points must be at least 1")
        @Schema(example = "50")
        Integer points,

        @NotBlank(message = "Reason is required")
        @Size(max = 250)
        @Schema(example = "Completed plastic recycling drop-off")
        String reason,

        @NotBlank(message = "Source service is required")
        @Size(max = 80)
        @Schema(example = "recycling")
        String sourceService,

        @Size(max = 120)
        @Schema(example = "rec-101")
        String referenceId
) {
}
