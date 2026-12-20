package sportsclub.exception;


public class ClubException extends Exception {

    private static final long serialVersionUID = 1L;

 
    public ClubException(String message) {
        super(message);
    }

    public ClubException(String message, Throwable cause) {
        super(message, cause);
    }
}
