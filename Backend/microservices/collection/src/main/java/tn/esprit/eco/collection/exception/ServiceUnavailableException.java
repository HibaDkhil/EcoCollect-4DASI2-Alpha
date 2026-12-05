package tn.esprit.eco.collection.exception;

/** Thrown when a downstream service cannot be reached (503). */
public class ServiceUnavailableException extends RuntimeException {
    public ServiceUnavailableException(String message) {
        super(message);
    }
}
