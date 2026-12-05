package tn.esprit.eco.campaign.exception;

/**
 * Thrown when campaign input violates business rules (e.g., endDate before startDate).
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
