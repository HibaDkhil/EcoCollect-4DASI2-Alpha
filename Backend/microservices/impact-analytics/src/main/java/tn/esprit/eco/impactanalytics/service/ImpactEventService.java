package tn.esprit.eco.impactanalytics.service;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import tn.esprit.eco.impactanalytics.dto.ImpactEventRequest;
import tn.esprit.eco.impactanalytics.dto.ImpactEventResponse;
import tn.esprit.eco.impactanalytics.dto.ProcessedEventRequest;
import tn.esprit.eco.impactanalytics.entity.ImpactEvent;
import tn.esprit.eco.impactanalytics.exception.ImpactResourceNotFoundException;
import tn.esprit.eco.impactanalytics.repository.ImpactEventRepository;

@Service
public class ImpactEventService {
    private final ImpactEventRepository repository;

    public ImpactEventService(ImpactEventRepository repository) {
        this.repository = repository;
    }

    public ImpactEventResponse ingest(ImpactEventRequest request) {
        var existing = repository.findByEventId(request.eventId());
        if (existing.isPresent()) {
            return toResponse(existing.get());
        }

        ImpactEvent event = new ImpactEvent();
        event.setEventId(request.eventId());
        event.setEventType(request.eventType());
        event.setSourceService(request.sourceService());
        event.setOccurredAt(request.occurredAt());
        event.setPayload(request.payload());
        event.setProcessed(false);

        try {
            return toResponse(repository.save(event));
        } catch (DuplicateKeyException exception) {
            // A producer retry can race another request with the same event ID.
            return repository.findByEventId(request.eventId())
                    .map(this::toResponse)
                    .orElseThrow(() -> exception);
        }
    }

    public Page<ImpactEventResponse> findAll(Boolean processed, Pageable pageable) {
        Page<ImpactEvent> events = processed == null
                ? repository.findAll(pageable)
                : repository.findByProcessed(processed, pageable);
        return events.map(this::toResponse);
    }

    public ImpactEventResponse findById(String id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ImpactResourceNotFoundException("Impact event", id));
    }

    public ImpactEventResponse updateProcessed(String id, ProcessedEventRequest request) {
        ImpactEvent event = repository.findById(id)
                .orElseThrow(() -> new ImpactResourceNotFoundException("Impact event", id));
        event.setProcessed(request.processed());
        return toResponse(repository.save(event));
    }

    private ImpactEventResponse toResponse(ImpactEvent event) {
        return new ImpactEventResponse(
                event.getId(), event.getEventId(), event.getEventType(),
                event.getSourceService(), event.getOccurredAt(),
                event.getPayload(), event.isProcessed());
    }
}
