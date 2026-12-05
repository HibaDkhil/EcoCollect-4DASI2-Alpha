package tn.esprit.eco.collection.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.eco.collection.client.RecyclingClient;
import tn.esprit.eco.collection.dto.CollectionRequestInput;
import tn.esprit.eco.collection.dto.CollectionRequestResponse;
import tn.esprit.eco.collection.entity.CollectionRequest;
import tn.esprit.eco.collection.entity.CollectionTask;
import tn.esprit.eco.collection.entity.RequestStatus;
import tn.esprit.eco.collection.entity.TaskStatus;
import tn.esprit.eco.collection.exception.BadRequestException;
import tn.esprit.eco.collection.exception.InvalidStateException;
import tn.esprit.eco.collection.exception.ResourceNotFoundException;
import tn.esprit.eco.collection.repository.CollectionRequestRepository;

import java.util.List;
import java.util.Map;

/** Business logic for citizen collection requests. */
@Service
@Transactional
public class CollectionRequestService {

    private final CollectionRequestRepository requestRepository;
    private final RecyclingClient recyclingClient;

    public CollectionRequestService(CollectionRequestRepository requestRepository, RecyclingClient recyclingClient) {
        this.requestRepository = requestRepository;
        this.recyclingClient = recyclingClient;
    }

    @Transactional(readOnly = true)
    public List<CollectionRequestResponse> getAll(RequestStatus status, String citizenId) {
        boolean hasCitizen = citizenId != null && !citizenId.isBlank();
        List<CollectionRequest> requests;
        if (hasCitizen && status != null) {
            requests = requestRepository.findByCitizenIdAndStatus(citizenId.trim(), status);
        } else if (hasCitizen) {
            requests = requestRepository.findByCitizenId(citizenId.trim());
        } else if (status != null) {
            requests = requestRepository.findByStatus(status);
        } else {
            requests = requestRepository.findAll();
        }
        return requests.stream().map(CollectionRequestResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public CollectionRequestResponse getById(Long id) {
        return CollectionRequestResponse.fromEntity(findOrThrow(id));
    }

    public CollectionRequestResponse create(CollectionRequestInput input) {
        validateCoordinates(input);
        CollectionRequest request = new CollectionRequest();
        apply(request, input);
        request.setStatus(RequestStatus.PENDING);
        return CollectionRequestResponse.fromEntity(requestRepository.save(request));
    }

    public CollectionRequestResponse update(Long id, CollectionRequestInput input) {
        validateCoordinates(input);
        CollectionRequest request = findOrThrow(id);
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new InvalidStateException("Only PENDING requests can be modified (current: " + request.getStatus() + ")");
        }
        apply(request, input);
        return CollectionRequestResponse.fromEntity(requestRepository.save(request));
    }

    /** Allowed manual transitions: PENDING -> ACCEPTED | REJECTED | CANCELLED, ACCEPTED -> CANCELLED. */
    public CollectionRequestResponse updateStatus(Long id, RequestStatus newStatus) {
        CollectionRequest request = findOrThrow(id);
        RequestStatus current = request.getStatus();
        boolean allowed = (current == RequestStatus.PENDING
                && (newStatus == RequestStatus.ACCEPTED || newStatus == RequestStatus.REJECTED
                || newStatus == RequestStatus.CANCELLED))
                || (current == RequestStatus.ACCEPTED && newStatus == RequestStatus.CANCELLED);
        if (!allowed) {
            throw new InvalidStateException("Transition " + current + " -> " + newStatus + " is not allowed"
                    + (newStatus == RequestStatus.COMPLETED ? " (COMPLETED is set automatically when tasks finish)" : ""));
        }
        request.setStatus(newStatus);
        if (newStatus == RequestStatus.CANCELLED) {
            for (CollectionTask task : request.getTasks()) {
                if (task.getStatus() != TaskStatus.COMPLETED && task.getStatus() != TaskStatus.CANCELLED) {
                    task.setStatus(TaskStatus.CANCELLED);
                }
            }
        }
        return CollectionRequestResponse.fromEntity(requestRepository.save(request));
    }

    public void delete(Long id) {
        requestRepository.delete(findOrThrow(id));
    }

    /** Sync REST call to the Recycling service to find centers close to the request location. */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> findNearbyRecyclingCenters(Long id) {
        CollectionRequest request = findOrThrow(id);
        if (request.getLatitude() == null || request.getLongitude() == null) {
            throw new BadRequestException("This request has no coordinates");
        }
        return recyclingClient.findNearbyCenters(request.getLatitude(), request.getLongitude());
    }

    private CollectionRequest findOrThrow(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Collection request not found with id: " + id));
    }

    private void validateCoordinates(CollectionRequestInput input) {
        if ((input.latitude() == null) != (input.longitude() == null)) {
            throw new BadRequestException("Latitude and longitude must be provided together");
        }
    }

    private void apply(CollectionRequest request, CollectionRequestInput input) {
        request.setCitizenId(input.citizenId().trim());
        request.setReportId(input.reportId());
        request.setDescription(input.description().trim());
        request.setLatitude(input.latitude());
        request.setLongitude(input.longitude());
    }
}
