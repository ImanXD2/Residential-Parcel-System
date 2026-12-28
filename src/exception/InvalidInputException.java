package exception;

/**
 * Thrown when required parcel, staff, or slot input is missing or invalid.
 */
public class InvalidInputException extends Exception {
    public InvalidInputException(String msg) {
        super(msg);
    }
}
