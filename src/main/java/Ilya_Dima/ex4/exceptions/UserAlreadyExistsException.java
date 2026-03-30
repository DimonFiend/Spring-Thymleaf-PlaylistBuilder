package Ilya_Dima.ex4.exceptions;

/**
 * Defines a custom exception for when a user already exists in the db.
 */
public class UserAlreadyExistsException extends Exception {
    public UserAlreadyExistsException() {
        super();
    }

    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
