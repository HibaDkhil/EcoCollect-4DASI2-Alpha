package tn.esprit.eco.reward.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reward_profiles")
public class RewardProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String userId;

    @Column(nullable = false, length = 120)
    private String displayName;

    @Column(nullable = false)
    private Integer totalPoints = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BadgeLevel badgeLevel = BadgeLevel.BRONZE;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void touch() {
        this.updatedAt = LocalDateTime.now();
        if (this.totalPoints == null) {
            this.totalPoints = 0;
        }
        this.badgeLevel = computeBadge(this.totalPoints);
    }

    public static BadgeLevel computeBadge(int points) {
        if (points >= 1500) return BadgeLevel.ECO_AMBASSADOR;
        if (points >= 500) return BadgeLevel.GOLD;
        if (points >= 100) return BadgeLevel.SILVER;
        return BadgeLevel.BRONZE;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public Integer getTotalPoints() { return totalPoints; }
    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
        this.badgeLevel = computeBadge(totalPoints != null ? totalPoints : 0);
    }

    public BadgeLevel getBadgeLevel() { return badgeLevel; }
    public void setBadgeLevel(BadgeLevel badgeLevel) { this.badgeLevel = badgeLevel; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
