package tn.esprit.eco.collection.dto;

import tn.esprit.eco.collection.entity.CollectionTask;
import tn.esprit.eco.collection.entity.TaskStatus;

import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        Long requestId,
        String agentId,
        LocalDateTime scheduledDate,
        LocalDateTime completedDate,
        Double collectedWeight,
        TaskStatus status,
        ScheduleResponse schedule) {

    public static TaskResponse fromEntity(CollectionTask t) {
        return new TaskResponse(t.getId(), t.getRequest().getId(), t.getAgentId(), t.getScheduledDate(),
                t.getCompletedDate(), t.getCollectedWeight(), t.getStatus(),
                t.getSchedule() == null ? null : ScheduleResponse.fromEntity(t.getSchedule()));
    }
}
