package tn.esprit.eco.collection.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Schema(description = "Payload to create a task for a request (agent optional)")
public record TaskInput(
        @Size(max = 120, message = "Agent ID must not exceed 120 characters")
        @Schema(example = "agent-7")
        String agentId,

        @Schema(example = "2026-12-10T09:00:00")
        LocalDateTime scheduledDate) {
}
