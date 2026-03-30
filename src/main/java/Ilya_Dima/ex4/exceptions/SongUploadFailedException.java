package Ilya_Dima.ex4.exceptions;

/**
 * Defines a custom exception for upload failure.
 */
public class SongUploadFailedException extends Exception {
    public SongUploadFailedException(String message) {
        super(message);
    }
}
