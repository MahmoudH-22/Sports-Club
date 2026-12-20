package sportsclub.exception;

/**
 * Thrown when two time slots overlap (for example, a coach booked for two activities at the same time).
 */
public class ScheduleConflictException extends ClubException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message for the user.
     *
     * @param message what went wrong
     */
    public ScheduleConflictException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the original error that caused it.
     *
     * @param message what went wrong
     * @param cause   the original exception (kept so it is not lost)
     */
    public ScheduleConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
