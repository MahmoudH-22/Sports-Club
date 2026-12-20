package sportsclub.exception;

/**
 * Thrown when a member has already joined the maximum number of activities for their membership type.
 */
public class ActivityLimitReachedException extends EnrollmentException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message for the user.
     *
     * @param message what went wrong
     */
    public ActivityLimitReachedException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the original error that caused it.
     *
     * @param message what went wrong
     * @param cause   the original exception (kept so it is not lost)
     */
    public ActivityLimitReachedException(String message, Throwable cause) {
        super(message, cause);
    }
}
