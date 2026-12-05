package tn.esprit.eco.collection.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Schema(description = "Time window planned for a task")
public record ScheduleInput(
        @NotNull(message = "Start time is required")
        @Schema(example = "2026-12-10T09:00:00")
        LocalDateTime startTime,

        @NotNull(message = "End time is required")
        @Schema(example = "2026-12-10T11:00:00")
        LocalDateTime endTime,

        @Size(max = 500, message = "Notes must not exceed 500 characters")
        @Schema(example = "Bring the large truck")
        String notes) {
}
