package tn.esprit.eco.recycling.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * JPA entity representing a verified material drop-off/recycling record.
 */
@Entity
@Table(name = "recycling_records")
public class RecyclingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "center_id", nullable = false)
    private RecyclingCenter center;

    @Column(nullable = false, length = 120)
    private String citizenId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MaterialType materialType;

    @Column(nullable = false)
    private Double weightKg;

    @Column(nullable = false)
    private Integer pointsEarned;

    @Column(nullable = false, updatable = false)
    private LocalDateTime recycledAt;

    @PrePersist
    protected void onCreate() {
        this.recycledAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public RecyclingCenter getCenter() { return center; }
    public void setCenter(RecyclingCenter center) { this.center = center; }

    public String getCitizenId() { return citizenId; }
    public void setCitizenId(String citizenId) { this.citizenId = citizenId; }

    public MaterialType getMaterialType() { return materialType; }
    public void setMaterialType(MaterialType materialType) { this.materialType = materialType; }

    public Double getWeightKg() { return weightKg; }
    public void setWeightKg(Double weightKg) { this.weightKg = weightKg; }

    public Integer getPointsEarned() { return pointsEarned; }
    public void setPointsEarned(Integer pointsEarned) { this.pointsEarned = pointsEarned; }

    public LocalDateTime getRecycledAt() { return recycledAt; }
}
