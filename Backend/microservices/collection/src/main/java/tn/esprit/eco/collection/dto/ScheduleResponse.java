package tn.esprit.eco.collection.dto;

import tn.esprit.eco.collection.entity.CollectionSchedule;

import java.time.LocalDateTime;

public record ScheduleResponse(Long id, Long taskId, LocalDateTime startTime, LocalDateTime endTime, String notes) {

    public static ScheduleResponse fromEntity(CollectionSchedule s) {
        return new ScheduleResponse(s.getId(), s.getTask().getId(), s.getStartTime(), s.getEndTime(), s.getNotes());
    }
}
