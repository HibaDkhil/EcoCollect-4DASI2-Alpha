package tn.esprit.eco.collection.exception;

/** Thrown when a status transition is not allowed (409). */
public class InvalidStateException extends RuntimeException {
    public InvalidStateException(String message) {
        super(message);
    }
}
