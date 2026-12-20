package sportsclub.exception;

/**
 * Thrown when the club data cannot be saved or loaded. It wraps the original {@code IOException} or {@code ClassNotFoundException} as its cause (rethrowing).
 */
public class DataStoreException extends ClubException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message for the user.
     *
     * @param message what went wrong
     */
    public DataStoreException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the original error that caused it.
     *
     * @param message what went wrong
     * @param cause   the original exception (kept so it is not lost)
     */
    public DataStoreException(String message, Throwable cause) {
        super(message, cause);
    }
}
