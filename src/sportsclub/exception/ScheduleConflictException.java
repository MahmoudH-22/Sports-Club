package sportsclub.exception;


public class ScheduleConflictException extends ClubException {

    private static final long serialVersionUID = 1L;

   
    public ScheduleConflictException(String message) {
        super(message);
    }

    public ScheduleConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
