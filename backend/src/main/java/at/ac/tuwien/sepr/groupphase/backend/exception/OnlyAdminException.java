package at.ac.tuwien.sepr.groupphase.backend.exception;

public class OnlyAdminException extends RuntimeException {
    public OnlyAdminException(String message) {
        super(message);
    }

    public OnlyAdminException(String message, Throwable cause) {
        super(message, cause);
    }
}
