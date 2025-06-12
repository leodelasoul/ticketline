package at.ac.tuwien.sepr.groupphase.backend.exception;

public class OnlySelfUpdateException extends RuntimeException {
    public OnlySelfUpdateException(String message) {
        super(message);
    }

}
