package tn.esprit.eco.collection.exception;

/** Thrown when a request, task or schedule cannot be found (404). */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
