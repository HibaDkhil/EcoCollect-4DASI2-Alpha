package tn.esprit.eco.impactanalytics.entity;

import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

@Document(collection = "campaign_statistics")
@CompoundIndex(
        name = "campaign_location_period_uq",
        def = "{'campaignId': 1, 'location': 1, 'period': 1}",
        unique = true
)
public class CampaignStatistic {
    @MongoId(FieldType.OBJECT_ID)
    private String id;
    private Long campaignId;
    private Integer participantsCount;
    private Integer completedActivities;
    private String location;
    private String period;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Long getCampaignId() { return campaignId; }
    public void setCampaignId(Long campaignId) { this.campaignId = campaignId; }
    public Integer getParticipantsCount() { return participantsCount; }
    public void setParticipantsCount(Integer participantsCount) { this.participantsCount = participantsCount; }
    public Integer getCompletedActivities() { return completedActivities; }
    public void setCompletedActivities(Integer completedActivities) { this.completedActivities = completedActivities; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
}
