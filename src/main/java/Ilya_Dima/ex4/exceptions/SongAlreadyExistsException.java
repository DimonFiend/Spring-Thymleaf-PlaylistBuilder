package Ilya_Dima.ex4.exceptions;

/**
 * Defines a custom exception for when a song already exists in the db.
 */
public class SongAlreadyExistsException extends Exception {
    public SongAlreadyExistsException(String message) {
        super(message);
    }
}
