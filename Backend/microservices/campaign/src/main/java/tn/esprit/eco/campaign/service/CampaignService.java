package tn.esprit.eco.campaign.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.eco.campaign.dto.CampaignRequest;
import tn.esprit.eco.campaign.dto.CampaignResponse;
import tn.esprit.eco.campaign.entity.Campaign;
import tn.esprit.eco.campaign.entity.CampaignStatus;
import tn.esprit.eco.campaign.exception.BadRequestException;
import tn.esprit.eco.campaign.exception.ResourceNotFoundException;
import tn.esprit.eco.campaign.repository.CampaignRepository;

import java.util.List;

/**
 * Business logic for managing environmental campaigns.
 */
@Service
@Transactional
public class CampaignService {

    private final CampaignRepository campaignRepository;

    public CampaignService(CampaignRepository campaignRepository) {
        this.campaignRepository = campaignRepository;
    }

    @Transactional(readOnly = true)
    public List<CampaignResponse> getAllCampaigns(CampaignStatus status, String search) {
        List<Campaign> campaigns;
        if (status != null) {
            campaigns = campaignRepository.findByStatus(status);
        } else if (search != null && !search.isBlank()) {
            campaigns = campaignRepository.findByTitleContainingIgnoreCase(search.trim());
        } else {
            campaigns = campaignRepository.findAll();
        }
        return campaigns.stream().map(CampaignResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public CampaignResponse getCampaignById(Long id) {
        Campaign campaign = findOrThrow(id);
        return CampaignResponse.fromEntity(campaign);
    }

    public CampaignResponse createCampaign(CampaignRequest request) {
        validateDates(request);
        Campaign campaign = new Campaign();
        applyRequest(campaign, request);
        if (campaign.getStatus() == null) {
            campaign.setStatus(CampaignStatus.UPCOMING);
        }
        return CampaignResponse.fromEntity(campaignRepository.save(campaign));
    }

    public CampaignResponse updateCampaign(Long id, CampaignRequest request) {
        validateDates(request);
        Campaign campaign = findOrThrow(id);
        applyRequest(campaign, request);
        return CampaignResponse.fromEntity(campaignRepository.save(campaign));
    }

    public CampaignResponse updateCampaignStatus(Long id, CampaignStatus status) {
        Campaign campaign = findOrThrow(id);
        campaign.setStatus(status);
        return CampaignResponse.fromEntity(campaignRepository.save(campaign));
    }

    public void deleteCampaign(Long id) {
        Campaign campaign = findOrThrow(id);
        campaignRepository.delete(campaign);
    }

    private Campaign findOrThrow(Long id) {
        return campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found with id: " + id));
    }

    private void validateDates(CampaignRequest request) {
        if (request.getStartDate() != null && request.getEndDate() != null
                && request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }
    }

    private void applyRequest(Campaign campaign, CampaignRequest request) {
        campaign.setTitle(request.getTitle().trim());
        campaign.setDescription(request.getDescription().trim());
        campaign.setLocation(request.getLocation() != null ? request.getLocation().trim() : null);
        campaign.setStartDate(request.getStartDate());
        campaign.setEndDate(request.getEndDate());
        if (request.getStatus() != null) {
            campaign.setStatus(request.getStatus());
        }
        campaign.setTargetParticipants(request.getTargetParticipants());
        campaign.setOrganizerId(request.getOrganizerId());
    }
}
