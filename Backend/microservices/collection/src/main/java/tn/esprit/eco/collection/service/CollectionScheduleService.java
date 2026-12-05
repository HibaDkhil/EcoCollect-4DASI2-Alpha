package tn.esprit.eco.collection.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.eco.collection.dto.ScheduleInput;
import tn.esprit.eco.collection.dto.ScheduleResponse;
import tn.esprit.eco.collection.entity.CollectionSchedule;
import tn.esprit.eco.collection.entity.CollectionTask;
import tn.esprit.eco.collection.entity.TaskStatus;
import tn.esprit.eco.collection.exception.BadRequestException;
import tn.esprit.eco.collection.exception.InvalidStateException;
import tn.esprit.eco.collection.exception.ResourceNotFoundException;
import tn.esprit.eco.collection.repository.CollectionScheduleRepository;
import tn.esprit.eco.collection.repository.CollectionTaskRepository;

/** Business logic for the (single) schedule of a task. */
@Service
@Transactional
public class CollectionScheduleService {

    private final CollectionScheduleRepository scheduleRepository;
    private final CollectionTaskRepository taskRepository;

    public CollectionScheduleService(CollectionScheduleRepository scheduleRepository,
                                     CollectionTaskRepository taskRepository) {
        this.scheduleRepository = scheduleRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public ScheduleResponse get(Long taskId) {
        return ScheduleResponse.fromEntity(scheduleRepository.findByTaskId(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("No schedule for task " + taskId)));
    }

    /** Creates the schedule if absent, otherwise replaces it. */
    public ScheduleResponse upsert(Long taskId, ScheduleInput input) {
        if (!input.endTime().isAfter(input.startTime())) {
            throw new BadRequestException("End time must be after start time");
        }
        CollectionTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Collection task not found with id: " + taskId));
        if (task.getStatus() == TaskStatus.COMPLETED || task.getStatus() == TaskStatus.CANCELLED) {
            throw new InvalidStateException("Cannot schedule a " + task.getStatus() + " task");
        }
        CollectionSchedule schedule = scheduleRepository.findByTaskId(taskId).orElseGet(() -> {
            CollectionSchedule s = new CollectionSchedule();
            s.setTask(task);
            return s;
        });
        schedule.setStartTime(input.startTime());
        schedule.setEndTime(input.endTime());
        schedule.setNotes(input.notes());
        return ScheduleResponse.fromEntity(scheduleRepository.save(schedule));
    }

    public void delete(Long taskId) {
        CollectionTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Collection task not found with id: " + taskId));
        CollectionSchedule schedule = scheduleRepository.findByTaskId(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("No schedule for task " + taskId));
        task.setSchedule(null);
        scheduleRepository.delete(schedule);
    }
}
