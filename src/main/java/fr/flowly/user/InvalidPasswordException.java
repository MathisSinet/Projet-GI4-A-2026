package fr.flowly.user;

/**
 * Levée lorsqu'un mot de passe ne respecte pas les critères de sécurité.
 */
public class InvalidPasswordException extends RuntimeException {
	private static final long serialVersionUID = 1L;
    public InvalidPasswordException(String message) {
        super(message);
    }
}
