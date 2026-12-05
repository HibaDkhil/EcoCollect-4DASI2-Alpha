package tn.esprit.eco.collection.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.eco.collection.dto.CollectionRequestInput;
import tn.esprit.eco.collection.dto.CollectionRequestResponse;
import tn.esprit.eco.collection.dto.TaskInput;
import tn.esprit.eco.collection.dto.TaskResponse;
import tn.esprit.eco.collection.entity.RequestStatus;
import tn.esprit.eco.collection.service.CollectionRequestService;
import tn.esprit.eco.collection.service.CollectionTaskService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/collections/requests")
@Tag(name = "Collection requests", description = "Citizen waste collection requests")
public class CollectionRequestController {

    private final CollectionRequestService requestService;
    private final CollectionTaskService taskService;

    public CollectionRequestController(CollectionRequestService requestService, CollectionTaskService taskService) {
        this.requestService = requestService;
        this.taskService = taskService;
    }

    @GetMapping
    @Operation(summary = "List collection requests", description = "Optionally filter by status and/or citizenId")
    public ResponseEntity<List<CollectionRequestResponse>> getAll(
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) String citizenId) {
        return ResponseEntity.ok(requestService.getAll(status, citizenId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a collection request by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Request found"),
            @ApiResponse(responseCode = "404", description = "Request not found")
    })
    public ResponseEntity<CollectionRequestResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(requestService.getById(id));
    }

    @PostMapping
    @Operation(summary = "Submit a new collection request (status PENDING)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Request created"),
            @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public ResponseEntity<CollectionRequestResponse> create(@Valid @RequestBody CollectionRequestInput input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(requestService.create(input));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a PENDING collection request")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Request updated"),
            @ApiResponse(responseCode = "404", description = "Request not found"),
            @ApiResponse(responseCode = "409", description = "Request is no longer PENDING")
    })
    public ResponseEntity<CollectionRequestResponse> update(@PathVariable Long id,
                                                            @Valid @RequestBody CollectionRequestInput input) {
        return ResponseEntity.ok(requestService.update(id, input));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Accept, reject or cancel a request",
            description = "PENDING -> ACCEPTED|REJECTED|CANCELLED, ACCEPTED -> CANCELLED. COMPLETED is automatic.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status updated"),
            @ApiResponse(responseCode = "404", description = "Request not found"),
            @ApiResponse(responseCode = "409", description = "Transition not allowed")
    })
    public ResponseEntity<CollectionRequestResponse> updateStatus(@PathVariable Long id,
                                                                  @RequestParam RequestStatus status) {
        return ResponseEntity.ok(requestService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a request (and its tasks and schedules)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Request deleted"),
            @ApiResponse(responseCode = "404", description = "Request not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        requestService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/tasks")
    @Operation(summary = "Create a task for a request",
            description = "With an agentId the task is ASSIGNED, otherwise UNASSIGNED. The request becomes ACCEPTED.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Task created"),
            @ApiResponse(responseCode = "404", description = "Request not found"),
            @ApiResponse(responseCode = "409", description = "Request cannot receive tasks")
    })
    public ResponseEntity<TaskResponse> createTask(@PathVariable Long id, @Valid @RequestBody TaskInput input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createForRequest(id, input));
    }

    @GetMapping("/{id}/tasks")
    @Operation(summary = "List the tasks of a request")
    public ResponseEntity<List<TaskResponse>> getTasks(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getByRequest(id));
    }

    @GetMapping("/{id}/recycling-centers")
    @Operation(summary = "Find recycling centers near the request location",
            description = "Synchronous REST call to the Recycling service (GET /api/recycling/centers/nearby)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Centers returned"),
            @ApiResponse(responseCode = "400", description = "Request has no coordinates"),
            @ApiResponse(responseCode = "503", description = "Recycling service unreachable")
    })
    public ResponseEntity<List<Map<String, Object>>> nearbyCenters(@PathVariable Long id) {
        return ResponseEntity.ok(requestService.findNearbyRecyclingCenters(id));
    }
}
