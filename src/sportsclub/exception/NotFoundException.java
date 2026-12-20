package sportsclub.exception;

/**
 * Thrown when a member, coach, activity or payment with the given ID does not exist.
 */
public class NotFoundException extends ClubException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message for the user.
     *
     * @param message what went wrong
     */
    public NotFoundException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the original error that caused it.
     *
     * @param message what went wrong
     * @param cause   the original exception (kept so it is not lost)
     */
    public NotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
