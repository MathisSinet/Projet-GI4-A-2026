package fr.flowly.user;

import java.io.File;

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
     * @throws InvalidPasswordException 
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

	/**
     * Modifies the manager's organization type.
     */
    public void setType(ManagerType type) { this.type = type; }
    
    /**
     * Adds a new tourist site or point of interest to the application map.
     * (Business logic to be implemented).
     */
    public void addSite() { }

    /**
     * Removes an existing tourist site from the database and the map.
     * (Business logic to be implemented).
     */
    public void removeSite(){ }
    
    /**
     * Updates the geographic coordinates of an existing tourist site to move it on the map.
     * (Business logic to be implemented).
     */
    public void moveSite() { }
    
    /**
     * Imports a batch of tourist sites from an external data file.
     * @param file The source file containing site data (e.g., CSV, JSON, XML).
     */
    public void importSites(File file) {}
    
    /**
     * Exports the current map and all its sites as a binary file.
     * Useful for backups or optimized data transfers.
     * @param path The local or network path where the binary file will be generated.
     */
    public void exportMapBinary(String path) {}
    
}
