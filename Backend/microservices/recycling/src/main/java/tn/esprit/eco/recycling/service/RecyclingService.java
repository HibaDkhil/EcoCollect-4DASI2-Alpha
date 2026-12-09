package tn.esprit.eco.recycling.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.eco.recycling.client.ImpactClient;
import tn.esprit.eco.recycling.client.RewardClient;
import tn.esprit.eco.recycling.config.RabbitConfig;
import tn.esprit.eco.recycling.dto.RecyclingCenterRequest;
import tn.esprit.eco.recycling.dto.RecyclingCenterResponse;
import tn.esprit.eco.recycling.dto.RecyclingRecordRequest;
import tn.esprit.eco.recycling.dto.RecyclingRecordResponse;
import tn.esprit.eco.recycling.entity.MaterialType;
import tn.esprit.eco.recycling.entity.RecyclingCenter;
import tn.esprit.eco.recycling.entity.RecyclingRecord;
import tn.esprit.eco.recycling.exception.BadRequestException;
import tn.esprit.eco.recycling.exception.ResourceNotFoundException;
import tn.esprit.eco.recycling.repository.RecyclingCenterRepository;
import tn.esprit.eco.recycling.repository.RecyclingRecordRepository;

import java.time.Instant;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Business logic for recycling centers, accepted materials, nearby search, and recycling records.
 */
@Service
@Transactional
public class RecyclingService {

    private static final Logger log = LoggerFactory.getLogger(RecyclingService.class);
    private static final double EARTH_RADIUS_KM = 6371.0;

    private final RecyclingCenterRepository centerRepository;
    private final RecyclingRecordRepository recordRepository;
    private final RewardClient rewardClient;
    private final ImpactClient impactClient;
    private final RabbitTemplate rabbitTemplate;

    public RecyclingService(RecyclingCenterRepository centerRepository,
                            RecyclingRecordRepository recordRepository,
                            RewardClient rewardClient,
                            ImpactClient impactClient,
                            RabbitTemplate rabbitTemplate) {
        this.centerRepository = centerRepository;
        this.recordRepository = recordRepository;
        this.rewardClient = rewardClient;
        this.impactClient = impactClient;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional(readOnly = true)
    public List<RecyclingCenterResponse> getAllCenters(String city, MaterialType material, Boolean activeOnly) {
        List<RecyclingCenter> centers;
        if (Boolean.TRUE.equals(activeOnly)) {
            centers = centerRepository.findByActiveTrue();
        } else if (city != null && !city.isBlank()) {
            centers = centerRepository.findByCityIgnoreCase(city.trim());
        } else if (material != null) {
            centers = centerRepository.findByAcceptedMaterialsContaining(material);
        } else {
            centers = centerRepository.findAll();
        }
        return centers.stream()
                .filter(c -> city == null || city.isBlank() || c.getCity().equalsIgnoreCase(city.trim()))
                .filter(c -> material == null || c.getAcceptedMaterials().contains(material))
                .map(RecyclingCenterResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public RecyclingCenterResponse getCenterById(Long id) {
        return RecyclingCenterResponse.fromEntity(findCenterOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<RecyclingCenterResponse> findNearbyCenters(double latitude, double longitude, double radiusKm) {
        if (radiusKm <= 0) {
            throw new BadRequestException("radiusKm must be positive");
        }
        return centerRepository.findByActiveTrue().stream()
                .map(center -> {
                    double dist = haversineKm(latitude, longitude, center.getLatitude(), center.getLongitude());
                    return RecyclingCenterResponse.fromEntity(center, Math.round(dist * 100.0) / 100.0);
                })
                .filter(res -> res.distanceKm() <= radiusKm)
                .sorted(Comparator.comparingDouble(RecyclingCenterResponse::distanceKm))
                .toList();
    }

    public RecyclingCenterResponse createCenter(RecyclingCenterRequest request) {
        RecyclingCenter center = new RecyclingCenter();
        applyCenter(center, request);
        return RecyclingCenterResponse.fromEntity(centerRepository.save(center));
    }

    public RecyclingCenterResponse updateCenter(Long id, RecyclingCenterRequest request) {
        RecyclingCenter center = findCenterOrThrow(id);
        applyCenter(center, request);
        return RecyclingCenterResponse.fromEntity(centerRepository.save(center));
    }

    public RecyclingCenterResponse updateCenterStatus(Long id, boolean active) {
        RecyclingCenter center = findCenterOrThrow(id);
        center.setActive(active);
        return RecyclingCenterResponse.fromEntity(centerRepository.save(center));
    }

    public void deleteCenter(Long id) {
        RecyclingCenter center = findCenterOrThrow(id);
        centerRepository.delete(center);
    }

    public RecyclingRecordResponse createRecord(RecyclingRecordRequest request) {
        RecyclingCenter center = findCenterOrThrow(request.centerId());
        if (!Boolean.TRUE.equals(center.getActive())) {
            throw new BadRequestException("Recycling center '" + center.getName() + "' is currently inactive");
        }
        if (!center.getAcceptedMaterials().contains(request.materialType())) {
            throw new BadRequestException("Center '" + center.getName() + "' does not accept " + request.materialType());
        }
        RecyclingRecord record = new RecyclingRecord();
        record.setCenter(center);
        record.setCitizenId(request.citizenId().trim());
        record.setMaterialType(request.materialType());
        record.setWeightKg(request.weightKg());
        record.setPointsEarned((int) Math.max(1, Math.round(request.weightKg() * 10)));
        RecyclingRecord saved = recordRepository.save(record);

        // Award eco-points via OpenFeign (graceful fallback if Reward service is down)
        try {
            rewardClient.awardPoints(Map.of(
                    "userId", saved.getCitizenId(),
                    "displayName", saved.getCitizenId(),
                    "points", saved.getPointsEarned(),
                    "reason", "Recycled " + saved.getWeightKg() + " kg of " + saved.getMaterialType(),
                    "sourceService", "recycling",
                    "referenceId", String.valueOf(saved.getId())
            ));
        } catch (Exception ex) {
            log.warn("Reward service unavailable during recycling fallback: {}", ex.getMessage());
        }

        // Send impact event via OpenFeign (graceful fallback if Impact Analytics is down)
        try {
            impactClient.recordEvent(Map.of(
                    "eventId", "rec-" + saved.getId() + "-" + UUID.randomUUID().toString().substring(0, 6),
                    "eventType", "RECYCLING_RECORDED",
                    "sourceService", "recycling",
                    "occurredAt", Instant.now().toString(),
                    "payload", Map.of(
                            "materialType", saved.getMaterialType().name(),
                            "weightKg", saved.getWeightKg(),
                            "centerName", center.getName()
                    )
            ));
        } catch (Exception ex) {
            log.warn("Impact Analytics unavailable during recycling fallback: {}", ex.getMessage());
        }

        // Publish async RabbitMQ event for Notification service
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EVENTS_EXCHANGE, "recycling.recorded", Map.of(
                    "userId", saved.getCitizenId(),
                    "title", "Recycling Drop-Off Verified",
                    "message", "You earned " + saved.getPointsEarned() + " eco-points for recycling " + saved.getWeightKg() + " kg at " + center.getName() + ".",
                    "category", "RECYCLING",
                    "sourceService", "recycling"
            ));
        } catch (Exception ex) {
            log.warn("RabbitMQ unavailable when publishing recycling.recorded: {}", ex.getMessage());
        }

        return RecyclingRecordResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<RecyclingRecordResponse> getRecords(String citizenId, Long centerId) {
        List<RecyclingRecord> records;
        if (citizenId != null && !citizenId.isBlank()) {
            records = recordRepository.findByCitizenIdOrderByRecycledAtDesc(citizenId.trim());
        } else if (centerId != null) {
            records = recordRepository.findByCenterIdOrderByRecycledAtDesc(centerId);
        } else {
            records = recordRepository.findAll();
        }
        return records.stream().map(RecyclingRecordResponse::fromEntity).toList();
    }

    private RecyclingCenter findCenterOrThrow(Long id) {
        return centerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recycling center not found with id: " + id));
    }

    private void applyCenter(RecyclingCenter center, RecyclingCenterRequest request) {
        center.setName(request.name().trim());
        center.setAddress(request.address().trim());
        center.setCity(request.city().trim());
        center.setLatitude(request.latitude());
        center.setLongitude(request.longitude());
        center.setAcceptedMaterials(new HashSet<>(request.acceptedMaterials()));
        center.setCapacityKg(request.capacityKg());
        center.setActive(request.active() != null ? request.active() : true);
        center.setPhone(request.phone() != null ? request.phone().trim() : null);
    }

    private double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * EARTH_RADIUS_KM * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
