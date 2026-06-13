package fr.flowly.user;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Tourist account.
 * A tourist can manage a navigation history.
 */
public class Tourist extends Account {
	/**
	 * Navigation history of site ids (most recent search last)
	 */
	private List<Integer> history;
	/**
	 * Maximum number of sites in the history
	 */
	private static final int HISTORY_MAX = 5;
	
	/**
     * Creates a Tourist account.
     * @param id The unique identifier for the tourist.
     * @param username The username.
     * @param pwd The password (will be hashed).
     * @param email The email address.
	 * @throws InvalidPasswordException if the password is invalid
     */
    public Tourist(int id, String username, String pwd, String email) throws InvalidPasswordException {
    	super(id, username, pwd, email);
		history = new ArrayList<>();
    }

	/**
	 * Returns the navigation history of site ids (most recent search last)
	 * @return the navigation history
	 */
    public List<Integer> getHistory() {
		if (history == null) {
			history = new ArrayList<>();
		}
		return history;
	}

	/**
	 * Adds a site to the navigation history of the tourist
	 * @param siteId id of the site to add
	 */
	protected void addToHistory(int siteId) {
		if (getHistory().contains(siteId)) {
			getHistory().removeIf(i -> i == siteId);
		}
		getHistory().add(siteId);
		if (getHistory().size() > HISTORY_MAX) {
			getHistory().removeFirst();
		}
	}
}