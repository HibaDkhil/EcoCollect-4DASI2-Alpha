package tn.esprit.eco.reward.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.eco.reward.dto.*;
import tn.esprit.eco.reward.entity.RewardCatalogItem;
import tn.esprit.eco.reward.entity.RewardProfile;
import tn.esprit.eco.reward.entity.RewardTransaction;
import tn.esprit.eco.reward.exception.InsufficientPointsException;
import tn.esprit.eco.reward.exception.ResourceNotFoundException;
import tn.esprit.eco.reward.repository.RewardCatalogItemRepository;
import tn.esprit.eco.reward.repository.RewardProfileRepository;
import tn.esprit.eco.reward.repository.RewardTransactionRepository;

import java.util.List;

/**
 * Business logic for eco-points, badge progression, reward catalog, and redemptions.
 */
@Service
@Transactional
public class RewardService {

    private final RewardProfileRepository profileRepository;
    private final RewardTransactionRepository transactionRepository;
    private final RewardCatalogItemRepository catalogRepository;

    public RewardService(RewardProfileRepository profileRepository,
                         RewardTransactionRepository transactionRepository,
                         RewardCatalogItemRepository catalogRepository) {
        this.profileRepository = profileRepository;
        this.transactionRepository = transactionRepository;
        this.catalogRepository = catalogRepository;
    }

    @Transactional(readOnly = true)
    public List<RewardProfileResponse> getLeaderboard() {
        return profileRepository.findAllByOrderByTotalPointsDesc().stream()
                .map(RewardProfileResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public RewardProfileResponse getProfile(String userId) {
        return RewardProfileResponse.fromEntity(
                profileRepository.findByUserId(userId.trim())
                        .orElseThrow(() -> new ResourceNotFoundException("Reward profile not found for user: " + userId))
        );
    }

    public RewardProfileResponse awardPoints(AwardPointsRequest request) {
        String uid = request.userId().trim();
        RewardProfile profile = profileRepository.findByUserId(uid)
                .orElseGet(() -> {
                    RewardProfile p = new RewardProfile();
                    p.setUserId(uid);
                    p.setDisplayName(request.displayName() != null && !request.displayName().isBlank()
                            ? request.displayName().trim() : uid);
                    p.setTotalPoints(0);
                    return p;
                });

        if (request.displayName() != null && !request.displayName().isBlank()) {
            profile.setDisplayName(request.displayName().trim());
        }
        profile.setTotalPoints(profile.getTotalPoints() + request.points());
        RewardProfile saved = profileRepository.save(profile);

        RewardTransaction tx = new RewardTransaction();
        tx.setUserId(uid);
        tx.setPoints(request.points());
        tx.setReason(request.reason().trim());
        tx.setSourceService(request.sourceService().trim());
        tx.setReferenceId(request.referenceId());
        transactionRepository.save(tx);

        return RewardProfileResponse.fromEntity(saved);
    }

    public RewardProfileResponse redeemReward(RedeemRewardRequest request) {
        String uid = request.userId().trim();
        RewardProfile profile = profileRepository.findByUserId(uid)
                .orElseThrow(() -> new ResourceNotFoundException("Reward profile not found for user: " + uid));
        RewardCatalogItem item = catalogRepository.findById(request.catalogItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Catalog item not found with id: " + request.catalogItemId()));

        if (!Boolean.TRUE.equals(item.getActive())) {
            throw new IllegalArgumentException("Reward catalog item is inactive");
        }
        if (profile.getTotalPoints() < item.getPointsCost()) {
            throw new InsufficientPointsException(
                    "Insufficient points: need " + item.getPointsCost() + ", available " + profile.getTotalPoints());
        }

        profile.setTotalPoints(profile.getTotalPoints() - item.getPointsCost());
        RewardProfile saved = profileRepository.save(profile);

        RewardTransaction tx = new RewardTransaction();
        tx.setUserId(uid);
        tx.setPoints(-item.getPointsCost());
        tx.setReason("Redeemed: " + item.getTitle());
        tx.setSourceService("reward");
        tx.setReferenceId(String.valueOf(item.getId()));
        transactionRepository.save(tx);

        return RewardProfileResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<RewardTransactionResponse> getTransactions(String userId) {
        List<RewardTransaction> txs = (userId != null && !userId.isBlank())
                ? transactionRepository.findByUserIdOrderByCreatedAtDesc(userId.trim())
                : transactionRepository.findAllByOrderByCreatedAtDesc();
        return txs.stream().map(RewardTransactionResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public List<CatalogItemResponse> getCatalog(Boolean activeOnly) {
        List<RewardCatalogItem> items = Boolean.TRUE.equals(activeOnly)
                ? catalogRepository.findByActiveTrueOrderByPointsCostAsc()
                : catalogRepository.findAll();
        return items.stream().map(CatalogItemResponse::fromEntity).toList();
    }

    public CatalogItemResponse createCatalogItem(CatalogItemRequest request) {
        RewardCatalogItem item = new RewardCatalogItem();
        applyCatalog(item, request);
        return CatalogItemResponse.fromEntity(catalogRepository.save(item));
    }

    public CatalogItemResponse updateCatalogItem(Long id, CatalogItemRequest request) {
        RewardCatalogItem item = catalogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catalog item not found with id: " + id));
        applyCatalog(item, request);
        return CatalogItemResponse.fromEntity(catalogRepository.save(item));
    }

    public void deleteCatalogItem(Long id) {
        RewardCatalogItem item = catalogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catalog item not found with id: " + id));
        catalogRepository.delete(item);
    }

    private void applyCatalog(RewardCatalogItem item, CatalogItemRequest request) {
        item.setTitle(request.title().trim());
        item.setDescription(request.description().trim());
        item.setPointsCost(request.pointsCost());
        item.setActive(request.active() != null ? request.active() : true);
    }
}
