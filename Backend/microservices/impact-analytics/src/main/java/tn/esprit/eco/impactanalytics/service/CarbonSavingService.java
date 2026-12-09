package tn.esprit.eco.impactanalytics.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import tn.esprit.eco.impactanalytics.dto.CarbonSavingCalculationRequest;
import tn.esprit.eco.impactanalytics.dto.CarbonSavingResponse;
import tn.esprit.eco.impactanalytics.entity.CarbonSaving;
import tn.esprit.eco.impactanalytics.exception.ImpactResourceNotFoundException;
import tn.esprit.eco.impactanalytics.repository.CarbonSavingRepository;

import java.time.Clock;

@Service
public class CarbonSavingService {
    private final CarbonSavingRepository repository;
    private final Clock clock;

    public CarbonSavingService(CarbonSavingRepository repository, Clock impactAnalyticsClock) {
        this.repository = repository;
        this.clock = impactAnalyticsClock;
    }

    public CarbonSavingResponse calculate(CarbonSavingCalculationRequest request) {
        double weight = request.recycledWeight();
        double factor = request.emissionFactor();
        if (!Double.isFinite(weight) || !Double.isFinite(factor)) {
            throw new IllegalArgumentException("Weight and emission factor must be finite numbers.");
        }

        double co2Saved = weight * factor;
        if (!Double.isFinite(co2Saved)) {
            throw new IllegalArgumentException("The CO2 savings calculation exceeds the supported range.");
        }

        CarbonSaving saving = new CarbonSaving();
        saving.setMaterial(request.material());
        saving.setRecycledWeight(weight);
        saving.setEmissionFactor(factor);
        saving.setCo2Saved(co2Saved);
        saving.setEmissionFactorSource(request.emissionFactorSource());
        saving.setCalculationDate(clock.instant());
        return toResponse(repository.save(saving));
    }

    public Page<CarbonSavingResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::toResponse);
    }

    public CarbonSavingResponse findById(String id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ImpactResourceNotFoundException("Carbon saving", id));
    }

    private CarbonSavingResponse toResponse(CarbonSaving saving) {
        return new CarbonSavingResponse(
                saving.getId(), saving.getMaterial(), saving.getRecycledWeight(),
                saving.getEmissionFactor(), saving.getCo2Saved(),
                saving.getEmissionFactorSource(), saving.getCalculationDate());
    }
}
