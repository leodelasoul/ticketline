package at.ac.tuwien.sepr.groupphase.backend.exception;

public class UserCreateVerificationException extends RuntimeException {
    public UserCreateVerificationException(String message) {
        super(message);
    }

    public UserCreateVerificationException(String message, Throwable cause) {
        super(message, cause);
    }
}
