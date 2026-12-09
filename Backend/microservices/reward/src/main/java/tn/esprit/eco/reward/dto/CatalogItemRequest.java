package tn.esprit.eco.reward.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Request to create or update a reward catalog item")
public record CatalogItemRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 150)
        @Schema(example = "Reusable Eco Tote Bag")
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 500)
        @Schema(example = "100% organic cotton shopping bag")
        String description,

        @NotNull(message = "Points cost is required")
        @Min(value = 10, message = "Points cost must be at least 10")
        @Schema(example = "100")
        Integer pointsCost,

        @Schema(example = "true")
        Boolean active
) {
}
