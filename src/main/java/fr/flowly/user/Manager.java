package fr.flowly.user;

/**
 * Represents a Manager account.
 * A manager owns tourist sites.
 */
public class Manager extends Account {
	/**
     * The type of organization the manager belongs to.
     */
    private ManagerType type;
    
    /**
     * Creates a Manager account.
     * @param id The unique identifier for the manager.
     * @param username The username.
     * @param pwd The password (will be hashed automatically).
     * @param email The email address.
     * @param type The manager's organization type (MUNICIPALITY, BUSINESS, STATE).
     * @throws InvalidPasswordException if the password is invalid
     */
    public Manager(int id, String username, String pwd, String email, ManagerType type) throws InvalidPasswordException {
        super(id, username, pwd, email);
        this.type = type;
    }
    
    /**
     * Retrieves the manager's organization type.
     * @return The manager's organization type (ManagerType).
     */
    public ManagerType getType() { return type; }
}
