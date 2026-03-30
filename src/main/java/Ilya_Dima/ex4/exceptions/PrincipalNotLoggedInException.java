package Ilya_Dima.ex4.exceptions;

/**
 * Defines a custom exception for when a user is not logged in, but still
 * in the site somehow.
 */
public class PrincipalNotLoggedInException extends Exception {
    public PrincipalNotLoggedInException() {
        super();
    }

    public PrincipalNotLoggedInException(String message) {
        super(message);
    }
}
