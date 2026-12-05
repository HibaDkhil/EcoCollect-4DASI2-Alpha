package tn.esprit.eco.campaign.exception;

/**
 * Thrown when a requested campaign cannot be found.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
