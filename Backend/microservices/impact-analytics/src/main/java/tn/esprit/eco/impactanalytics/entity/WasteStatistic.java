package tn.esprit.eco.impactanalytics.entity;

import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.Instant;

@Document(collection = "waste_statistics")
@CompoundIndex(
        name = "waste_location_material_period_uq",
        def = "{'location': 1, 'material': 1, 'period': 1}",
        unique = true
)
public class WasteStatistic {
    @MongoId(FieldType.OBJECT_ID)
    private String id;
    private String location;
    private String material;
    private Double collectedWeight;
    private Double recycledWeight;
    private String period;
    private Instant updatedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public Double getCollectedWeight() { return collectedWeight; }
    public void setCollectedWeight(Double collectedWeight) { this.collectedWeight = collectedWeight; }
    public Double getRecycledWeight() { return recycledWeight; }
    public void setRecycledWeight(Double recycledWeight) { this.recycledWeight = recycledWeight; }
    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
