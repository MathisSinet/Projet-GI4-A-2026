package fr.flowly.user;

/**
 * Thrown when an username already exists
 */
public class UsernameExistsException extends Exception {
	private static final long serialVersionUID = 1L;
    /**
     * Creates the exception
     * @param message exception message
     */
    public UsernameExistsException(String message) {
        super(message);
    }
}
