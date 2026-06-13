package fr.flowly.user;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Tourist account.
 * A tourist can manage favorites and a navigation history.
 */
public class Tourist extends Account {
	private List<Integer> history;
	private static final int HISTORY_MAX = 5;
	
	/**
     * Creates a Tourist account.
     * @param id The unique identifier for the tourist.
     * @param username The username.
     * @param pwd The password (will be hashed).
     * @param email The email address.
	 * @throws InvalidPasswordException 
     */
    public Tourist(int id, String username, String pwd, String email) throws InvalidPasswordException {
    	super(id, username, pwd, email);
		history = new ArrayList<>();
    }

    public List<Integer> getHistory() {
		if (history == null) {
			history = new ArrayList<>();
		}
		return history;
	}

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