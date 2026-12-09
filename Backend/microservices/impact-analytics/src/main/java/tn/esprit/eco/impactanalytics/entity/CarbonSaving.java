package tn.esprit.eco.impactanalytics.entity;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.Instant;

@Document(collection = "carbon_savings")
public class CarbonSaving {
    @MongoId(FieldType.OBJECT_ID)
    private String id;
    private String material;
    private Double recycledWeight;
    private Double emissionFactor;
    private Double co2Saved;
    private String emissionFactorSource;
    private Instant calculationDate;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public Double getRecycledWeight() { return recycledWeight; }
    public void setRecycledWeight(Double recycledWeight) { this.recycledWeight = recycledWeight; }
    public Double getEmissionFactor() { return emissionFactor; }
    public void setEmissionFactor(Double emissionFactor) { this.emissionFactor = emissionFactor; }
    public Double getCo2Saved() { return co2Saved; }
    public void setCo2Saved(Double co2Saved) { this.co2Saved = co2Saved; }
    public String getEmissionFactorSource() { return emissionFactorSource; }
    public void setEmissionFactorSource(String emissionFactorSource) { this.emissionFactorSource = emissionFactorSource; }
    public Instant getCalculationDate() { return calculationDate; }
    public void setCalculationDate(Instant calculationDate) { this.calculationDate = calculationDate; }
}
