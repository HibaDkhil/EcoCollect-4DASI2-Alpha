package tn.esprit.eco.impactanalytics.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import tn.esprit.eco.impactanalytics.dto.WasteStatisticRequest;
import tn.esprit.eco.impactanalytics.dto.WasteStatisticResponse;
import tn.esprit.eco.impactanalytics.entity.WasteStatistic;
import tn.esprit.eco.impactanalytics.exception.ImpactResourceNotFoundException;
import tn.esprit.eco.impactanalytics.repository.WasteStatisticRepository;

import java.time.Clock;

@Service
public class WasteStatisticService {
    private final WasteStatisticRepository repository;
    private final Clock clock;

    public WasteStatisticService(WasteStatisticRepository repository, Clock impactAnalyticsClock) {
        this.repository = repository;
        this.clock = impactAnalyticsClock;
    }

    public WasteStatisticResponse record(WasteStatisticRequest request) {
        if (request.recycledWeight() > request.collectedWeight()) {
            throw new IllegalArgumentException("Recycled weight cannot exceed collected weight.");
        }
        WasteStatistic statistic = repository
                .findByLocationAndMaterialAndPeriod(request.location(), request.material(), request.period())
                .orElseGet(WasteStatistic::new);

        statistic.setLocation(request.location());
        statistic.setMaterial(request.material());
        statistic.setCollectedWeight(request.collectedWeight());
        statistic.setRecycledWeight(request.recycledWeight());
        statistic.setPeriod(request.period());
        statistic.setUpdatedAt(clock.instant());
        return toResponse(repository.save(statistic));
    }

    public Page<WasteStatisticResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::toResponse);
    }

    public WasteStatisticResponse findById(String id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ImpactResourceNotFoundException("Waste statistic", id));
    }

    private WasteStatisticResponse toResponse(WasteStatistic statistic) {
        return new WasteStatisticResponse(
                statistic.getId(), statistic.getLocation(), statistic.getMaterial(),
                statistic.getCollectedWeight(), statistic.getRecycledWeight(),
                statistic.getPeriod(), statistic.getUpdatedAt());
    }
}
