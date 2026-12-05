package tn.esprit.eco.collection.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.eco.collection.dto.ScheduleInput;
import tn.esprit.eco.collection.dto.ScheduleResponse;
import tn.esprit.eco.collection.dto.TaskCompleteInput;
import tn.esprit.eco.collection.dto.TaskResponse;
import tn.esprit.eco.collection.entity.TaskStatus;
import tn.esprit.eco.collection.service.CollectionScheduleService;
import tn.esprit.eco.collection.service.CollectionTaskService;

import java.util.List;

@RestController
@RequestMapping("/api/collections/tasks")
@Tag(name = "Collection tasks", description = "Agent tasks and their schedules")
public class CollectionTaskController {

    private final CollectionTaskService taskService;
    private final CollectionScheduleService scheduleService;

    public CollectionTaskController(CollectionTaskService taskService, CollectionScheduleService scheduleService) {
        this.taskService = taskService;
        this.scheduleService = scheduleService;
    }

    @GetMapping
    @Operation(summary = "List tasks", description = "Optionally filter by status and/or agentId (agent's work list)")
    public ResponseEntity<List<TaskResponse>> getAll(@RequestParam(required = false) TaskStatus status,
                                                     @RequestParam(required = false) String agentId) {
        return ResponseEntity.ok(taskService.getAll(status, agentId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a task by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Task found"),
            @ApiResponse(responseCode = "404", description = "Task not found")
    })
    public ResponseEntity<TaskResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getById(id));
    }

    @PatchMapping("/{id}/assign")
    @Operation(summary = "Assign (or reassign) an agent to a task")
    public ResponseEntity<TaskResponse> assign(@PathVariable Long id, @RequestParam String agentId) {
        return ResponseEntity.ok(taskService.assign(id, agentId));
    }

    @PatchMapping("/{id}/start")
    @Operation(summary = "Agent starts the task (ASSIGNED -> IN_PROGRESS)")
    public ResponseEntity<TaskResponse> start(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.start(id));
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Complete the task with the collected weight (IN_PROGRESS -> COMPLETED)",
            description = "When no other task of the request is open, the request becomes COMPLETED.")
    public ResponseEntity<TaskResponse> complete(@PathVariable Long id, @Valid @RequestBody TaskCompleteInput input) {
        return ResponseEntity.ok(taskService.complete(id, input));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel a task that is not finished")
    public ResponseEntity<TaskResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.cancel(id));
    }

    @GetMapping("/{id}/schedule")
    @Operation(summary = "Get the schedule of a task")
    public ResponseEntity<ScheduleResponse> getSchedule(@PathVariable Long id) {
        return ResponseEntity.ok(scheduleService.get(id));
    }

    @PutMapping("/{id}/schedule")
    @Operation(summary = "Create or replace the schedule of a task")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Schedule saved"),
            @ApiResponse(responseCode = "400", description = "End time not after start time"),
            @ApiResponse(responseCode = "404", description = "Task not found")
    })
    public ResponseEntity<ScheduleResponse> upsertSchedule(@PathVariable Long id,
                                                           @Valid @RequestBody ScheduleInput input) {
        return ResponseEntity.ok(scheduleService.upsert(id, input));
    }

    @DeleteMapping("/{id}/schedule")
    @Operation(summary = "Delete the schedule of a task")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Long id) {
        scheduleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
