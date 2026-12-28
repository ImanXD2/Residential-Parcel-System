package exception;

/**
 * Thrown when attempting to register a parcel with a tracking number that already exists.
 */
public class DuplicateTrackingException extends Exception {
    public DuplicateTrackingException(String msg) {
        super(msg);
    }
}
