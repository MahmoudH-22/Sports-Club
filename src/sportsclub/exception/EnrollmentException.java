package sportsclub.exception;

/**
 * Thrown when a member cannot be enrolled in an activity.
 */
public class EnrollmentException extends ClubException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message for the user.
     *
     * @param message what went wrong
     */
    public EnrollmentException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the original error that caused it.
     *
     * @param message what went wrong
     * @param cause   the original exception (kept so it is not lost)
     */
    public EnrollmentException(String message, Throwable cause) {
        super(message, cause);
    }
}
