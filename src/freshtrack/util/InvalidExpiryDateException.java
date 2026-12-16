package freshtrack.util;

public class InvalidExpiryDateException extends IllegalArgumentException {
    public InvalidExpiryDateException(String message) {
        super(message);
    }
}