package tn.esprit.eco.report.exception;

/**
 * Thrown when a requested environmental report cannot be found.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
