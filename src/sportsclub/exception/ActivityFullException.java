package sportsclub.exception;


public class ActivityFullException extends EnrollmentException {

    private static final long serialVersionUID = 1L;

   
    public ActivityFullException(String message) {
        super(message);
    }

    public ActivityFullException(String message, Throwable cause) {
        super(message, cause);
    }
}
