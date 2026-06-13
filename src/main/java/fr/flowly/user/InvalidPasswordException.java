package fr.flowly.user;

/**
 * Thrown when a password does not meet security requirements.
 */
public class InvalidPasswordException extends Exception {
	private static final long serialVersionUID = 1L;
    /**
     * Creates the exception
     * @param message exception message
     */
    public InvalidPasswordException(String message) {
        super(message);
    }
}
