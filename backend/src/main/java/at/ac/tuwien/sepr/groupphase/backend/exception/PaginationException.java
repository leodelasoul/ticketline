package at.ac.tuwien.sepr.groupphase.backend.exception;

/**
 * Exception that signals invalid,
 * or unsupported pagination parameters.
 */
public class PaginationException extends RuntimeException {
    public PaginationException(String message) {
        super(message);
    }
}
