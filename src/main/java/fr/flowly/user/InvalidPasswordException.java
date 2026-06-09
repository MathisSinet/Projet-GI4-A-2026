package fr.flowly.user;

/**
 * Thrown when a password does not meet security requirements.
 */
public class InvalidPasswordException extends RuntimeException {
	private static final long serialVersionUID = 1L;
    public InvalidPasswordException(String message) {
        super(message);
    }
}
