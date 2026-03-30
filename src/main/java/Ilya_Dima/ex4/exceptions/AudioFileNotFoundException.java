package Ilya_Dima.ex4.exceptions;

/**
 * Defines a custom exception for when an audio file is missing / not found.
 */
public class AudioFileNotFoundException extends Exception {
    public AudioFileNotFoundException(String message) {
        super(message);
    }
}
