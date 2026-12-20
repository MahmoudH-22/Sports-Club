package sportsclub.exception;


public class AlreadyEnrolledException extends EnrollmentException {

    private static final long serialVersionUID = 1L;

  
    public AlreadyEnrolledException(String message) {
        super(message);
    }

    public AlreadyEnrolledException(String message, Throwable cause) {
        super(message, cause);
    }
}
