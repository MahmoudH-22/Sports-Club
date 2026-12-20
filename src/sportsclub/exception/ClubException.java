package sportsclub.exception;

/**
 * Base class for all of the club's own errors. It is a checked exception, so a method that can throw it must declare it with {@code throws} and the caller must handle it.
 */
public class ClubException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message for the user.
     *
     * @param message what went wrong
     */
    public ClubException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the original error that caused it.
     *
     * @param message what went wrong
     * @param cause   the original exception (kept so it is not lost)
     */
    public ClubException(String message, Throwable cause) {
        super(message, cause);
    }
}
