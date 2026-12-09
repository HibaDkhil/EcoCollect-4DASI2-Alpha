package tn.esprit.eco.impactanalytics.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import tn.esprit.eco.impactanalytics.dto.CampaignStatisticRequest;
import tn.esprit.eco.impactanalytics.dto.CampaignStatisticResponse;
import tn.esprit.eco.impactanalytics.entity.CampaignStatistic;
import tn.esprit.eco.impactanalytics.exception.ImpactResourceNotFoundException;
import tn.esprit.eco.impactanalytics.repository.CampaignStatisticRepository;

@Service
public class CampaignStatisticService {
    private final CampaignStatisticRepository repository;

    public CampaignStatisticService(CampaignStatisticRepository repository) {
        this.repository = repository;
    }

    public CampaignStatisticResponse record(CampaignStatisticRequest request) {
        CampaignStatistic statistic = repository
                .findByCampaignIdAndLocationAndPeriod(
                        request.campaignId(), request.location(), request.period())
                .orElseGet(CampaignStatistic::new);

        statistic.setCampaignId(request.campaignId());
        statistic.setParticipantsCount(request.participantsCount());
        statistic.setCompletedActivities(request.completedActivities());
        statistic.setLocation(request.location());
        statistic.setPeriod(request.period());
        return toResponse(repository.save(statistic));
    }

    public Page<CampaignStatisticResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::toResponse);
    }

    public CampaignStatisticResponse findById(String id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ImpactResourceNotFoundException("Campaign statistic", id));
    }

    private CampaignStatisticResponse toResponse(CampaignStatistic statistic) {
        return new CampaignStatisticResponse(
                statistic.getId(), statistic.getCampaignId(), statistic.getParticipantsCount(),
                statistic.getCompletedActivities(), statistic.getLocation(), statistic.getPeriod());
    }
}
