package Ilya_Dima.ex4.exceptions;

/**
 * Defines a custom exception for when a playlist is not found in the db.
 */
public class PlaylistNotFoundException extends RuntimeException {
    public PlaylistNotFoundException(String message) {
        super(message);
    }
}
