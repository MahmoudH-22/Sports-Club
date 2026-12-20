package sportsclub.exception;


public class InsufficientBalanceException extends PaymentException {

    private static final long serialVersionUID = 1L;

   
    public InsufficientBalanceException(String message) {
        super(message);
    }

  
    public InsufficientBalanceException(String message, Throwable cause) {
        super(message, cause);
    }
}
