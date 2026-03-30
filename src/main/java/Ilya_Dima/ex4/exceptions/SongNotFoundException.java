package Ilya_Dima.ex4.exceptions;

/**
 * Defines a custom exception for when a song doesnt exist in the db.
 */
public class SongNotFoundException extends Exception {
    public SongNotFoundException() {
        super();
    }
    public SongNotFoundException(String message) {
        super(message);
    }
}
