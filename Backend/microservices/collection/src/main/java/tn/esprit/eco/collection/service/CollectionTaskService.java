package tn.esprit.eco.collection.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.eco.collection.dto.TaskCompleteInput;
import tn.esprit.eco.collection.dto.TaskInput;
import tn.esprit.eco.collection.dto.TaskResponse;
import tn.esprit.eco.collection.entity.CollectionRequest;
import tn.esprit.eco.collection.entity.CollectionTask;
import tn.esprit.eco.collection.entity.RequestStatus;
import tn.esprit.eco.collection.entity.TaskStatus;
import tn.esprit.eco.collection.exception.BadRequestException;
import tn.esprit.eco.collection.exception.InvalidStateException;
import tn.esprit.eco.collection.exception.ResourceNotFoundException;
import tn.esprit.eco.collection.repository.CollectionRequestRepository;
import tn.esprit.eco.collection.repository.CollectionTaskRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic for collection tasks.
 * Task flow: UNASSIGNED -> ASSIGNED -> IN_PROGRESS -> COMPLETED (or CANCELLED).
 */
@Service
@Transactional
public class CollectionTaskService {

    private final CollectionTaskRepository taskRepository;
    private final CollectionRequestRepository requestRepository;

    public CollectionTaskService(CollectionTaskRepository taskRepository, CollectionRequestRepository requestRepository) {
        this.taskRepository = taskRepository;
        this.requestRepository = requestRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getAll(TaskStatus status, String agentId) {
        boolean hasAgent = agentId != null && !agentId.isBlank();
        List<CollectionTask> tasks;
        if (hasAgent && status != null) {
            tasks = taskRepository.findByAgentIdAndStatus(agentId.trim(), status);
        } else if (hasAgent) {
            tasks = taskRepository.findByAgentId(agentId.trim());
        } else if (status != null) {
            tasks = taskRepository.findByStatus(status);
        } else {
            tasks = taskRepository.findAll();
        }
        return tasks.stream().map(TaskResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getByRequest(Long requestId) {
        if (!requestRepository.existsById(requestId)) {
            throw new ResourceNotFoundException("Collection request not found with id: " + requestId);
        }
        return taskRepository.findByRequestId(requestId).stream().map(TaskResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse getById(Long id) {
        return TaskResponse.fromEntity(findOrThrow(id));
    }

    /** Creates a task for a request. With an agent the task is ASSIGNED, otherwise UNASSIGNED. */
    public TaskResponse createForRequest(Long requestId, TaskInput input) {
        CollectionRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Collection request not found with id: " + requestId));
        if (request.getStatus() != RequestStatus.PENDING && request.getStatus() != RequestStatus.ACCEPTED) {
            throw new InvalidStateException("Cannot create a task for a " + request.getStatus() + " request");
        }
        CollectionTask task = new CollectionTask();
        task.setRequest(request);
        task.setScheduledDate(input.scheduledDate());
        String agent = clean(input.agentId());
        task.setAgentId(agent);
        task.setStatus(agent != null ? TaskStatus.ASSIGNED : TaskStatus.UNASSIGNED);
        taskRepository.save(task);
        request.getTasks().add(task);
        request.setStatus(RequestStatus.ACCEPTED);
        requestRepository.save(request);
        return TaskResponse.fromEntity(task);
    }

    public TaskResponse assign(Long id, String agentId) {
        String agent = clean(agentId);
        if (agent == null) {
            throw new BadRequestException("Agent ID is required");
        }
        CollectionTask task = findOrThrow(id);
        if (task.getStatus() != TaskStatus.UNASSIGNED && task.getStatus() != TaskStatus.ASSIGNED) {
            throw new InvalidStateException("Cannot assign a " + task.getStatus() + " task");
        }
        task.setAgentId(agent);
        task.setStatus(TaskStatus.ASSIGNED);
        return TaskResponse.fromEntity(taskRepository.save(task));
    }

    public TaskResponse start(Long id) {
        CollectionTask task = findOrThrow(id);
        if (task.getStatus() != TaskStatus.ASSIGNED) {
            throw new InvalidStateException("Only ASSIGNED tasks can be started (current: " + task.getStatus() + ")");
        }
        task.setStatus(TaskStatus.IN_PROGRESS);
        return TaskResponse.fromEntity(taskRepository.save(task));
    }

    /** Completes the task and closes the parent request once no task remains open. */
    public TaskResponse complete(Long id, TaskCompleteInput input) {
        CollectionTask task = findOrThrow(id);
        if (task.getStatus() != TaskStatus.IN_PROGRESS) {
            throw new InvalidStateException("Only IN_PROGRESS tasks can be completed (current: " + task.getStatus() + ")");
        }
        task.setCollectedWeight(input.collectedWeight());
        task.setCompletedDate(LocalDateTime.now());
        task.setStatus(TaskStatus.COMPLETED);
        taskRepository.save(task);

        CollectionRequest request = task.getRequest();
        boolean anyOpen = request.getTasks().stream()
                .anyMatch(t -> t.getStatus() != TaskStatus.COMPLETED && t.getStatus() != TaskStatus.CANCELLED);
        if (!anyOpen) {
            request.setStatus(RequestStatus.COMPLETED);
            requestRepository.save(request);
        }
        return TaskResponse.fromEntity(task);
    }

    public TaskResponse cancel(Long id) {
        CollectionTask task = findOrThrow(id);
        if (task.getStatus() == TaskStatus.COMPLETED || task.getStatus() == TaskStatus.CANCELLED) {
            throw new InvalidStateException("Cannot cancel a " + task.getStatus() + " task");
        }
        task.setStatus(TaskStatus.CANCELLED);
        return TaskResponse.fromEntity(taskRepository.save(task));
    }

    private CollectionTask findOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Collection task not found with id: " + id));
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
