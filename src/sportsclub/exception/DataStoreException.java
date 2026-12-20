package sportsclub.exception;

public class DataStoreException extends ClubException {

    private static final long serialVersionUID = 1L;

 
    public DataStoreException(String message) {
        super(message);
    }


    public DataStoreException(String message, Throwable cause) {
        super(message, cause);
    }
}
