package sportsclub.exception;

/**
 * Thrown when a card payment is declined.
 */
public class PaymentDeclinedException extends PaymentException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message for the user.
     *
     * @param message what went wrong
     */
    public PaymentDeclinedException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the original error that caused it.
     *
     * @param message what went wrong
     * @param cause   the original exception (kept so it is not lost)
     */
    public PaymentDeclinedException(String message, Throwable cause) {
        super(message, cause);
    }
}
