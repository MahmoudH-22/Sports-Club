package sportsclub.exception;

public class ActivityLimitReachedException extends EnrollmentException {

    private static final long serialVersionUID = 1L;

 
    public ActivityLimitReachedException(String message) {
        super(message);
    }

    public ActivityLimitReachedException(String message, Throwable cause) {
        super(message, cause);
    }
}
