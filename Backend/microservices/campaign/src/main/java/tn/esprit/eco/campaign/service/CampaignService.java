package tn.esprit.eco.campaign.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.eco.campaign.client.RewardClient;
import tn.esprit.eco.campaign.config.RabbitConfig;
import tn.esprit.eco.campaign.dto.CampaignRequest;
import tn.esprit.eco.campaign.dto.CampaignResponse;
import tn.esprit.eco.campaign.entity.Campaign;
import tn.esprit.eco.campaign.entity.CampaignStatus;
import tn.esprit.eco.campaign.exception.BadRequestException;
import tn.esprit.eco.campaign.exception.ResourceNotFoundException;
import tn.esprit.eco.campaign.repository.CampaignRepository;

import java.util.List;
import java.util.Map;

/**
 * Business logic for managing environmental campaigns.
 */
@Service
@Transactional
public class CampaignService {

    private static final Logger log = LoggerFactory.getLogger(CampaignService.class);

    private final CampaignRepository campaignRepository;
    private final RewardClient rewardClient;
    private final RabbitTemplate rabbitTemplate;

    public CampaignService(CampaignRepository campaignRepository,
                           RewardClient rewardClient,
                           RabbitTemplate rabbitTemplate) {
        this.campaignRepository = campaignRepository;
        this.rewardClient = rewardClient;
        this.rabbitTemplate = rabbitTemplate;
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

    /**
     * Registers citizen participation, awards eco-points via OpenFeign (with fallback),
     * and publishes a RabbitMQ event for Notification.
     */
    public Map<String, Object> participate(Long id, String userId) {
        Campaign campaign = findOrThrow(id);
        if (campaign.getStatus() == CampaignStatus.CANCELLED || campaign.getStatus() == CampaignStatus.COMPLETED) {
            throw new BadRequestException("Cannot participate in a " + campaign.getStatus() + " campaign");
        }
        String uid = (userId == null || userId.isBlank()) ? "citizen" : userId.trim();

        boolean rewardAwarded = false;
        try {
            rewardClient.awardPoints(Map.of(
                    "userId", uid,
                    "displayName", uid,
                    "points", 30,
                    "reason", "Joined campaign: " + campaign.getTitle(),
                    "sourceService", "campaign",
                    "referenceId", String.valueOf(campaign.getId())
            ));
            rewardAwarded = true;
        } catch (Exception ex) {
            log.warn("Reward service unavailable during campaign participation fallback: {}", ex.getMessage());
        }

        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EVENTS_EXCHANGE, "campaign.participation.completed", Map.of(
                    "userId", uid,
                    "title", "Campaign Joined",
                    "message", "You joined '" + campaign.getTitle() + "' at " + (campaign.getLocation() != null ? campaign.getLocation() : "EcoCollect") + ".",
                    "category", "CAMPAIGN",
                    "sourceService", "campaign"
            ));
        } catch (Exception ex) {
            log.warn("RabbitMQ unavailable when publishing campaign event: {}", ex.getMessage());
        }

        return Map.of(
                "campaignId", campaign.getId(),
                "campaignTitle", campaign.getTitle(),
                "userId", uid,
                "pointsAwarded", rewardAwarded ? 30 : 0,
                "rewardServiceFallback", !rewardAwarded
        );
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
