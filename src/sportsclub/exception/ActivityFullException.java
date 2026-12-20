package sportsclub.exception;

/**
 * Thrown when an activity has no free places left.
 */
public class ActivityFullException extends EnrollmentException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message for the user.
     *
     * @param message what went wrong
     */
    public ActivityFullException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the original error that caused it.
     *
     * @param message what went wrong
     * @param cause   the original exception (kept so it is not lost)
     */
    public ActivityFullException(String message, Throwable cause) {
        super(message, cause);
    }
}
