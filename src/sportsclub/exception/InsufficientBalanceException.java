package sportsclub.exception;

/**
 * Thrown when a wallet does not have enough money for the payment.
 */
public class InsufficientBalanceException extends PaymentException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message for the user.
     *
     * @param message what went wrong
     */
    public InsufficientBalanceException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the original error that caused it.
     *
     * @param message what went wrong
     * @param cause   the original exception (kept so it is not lost)
     */
    public InsufficientBalanceException(String message, Throwable cause) {
        super(message, cause);
    }
}
