package tn.esprit.eco.impactanalytics.exception;

public class ImpactResourceNotFoundException extends RuntimeException {
    public ImpactResourceNotFoundException(String resource, String id) {
        super(resource + " was not found: " + id);
    }
}
