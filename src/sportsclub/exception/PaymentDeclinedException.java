package sportsclub.exception;


public class PaymentDeclinedException extends PaymentException {

    private static final long serialVersionUID = 1L;
    public PaymentDeclinedException(String message) {
        super(message);
    }

    public PaymentDeclinedException(String message, Throwable cause) {
        super(message, cause);
    }
}
