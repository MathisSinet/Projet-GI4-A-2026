package fr.flowly.user;

/**
 * Represents a Tourist account.
 * A tourist can manage favorites and a navigation history.
 */
public class Tourist extends Account {
	
	//private Set<Point> listFavorites = new HashSet<>();
	//private List<Point> listHistory = new ArrayList<>();
	//private static int max = 10;
	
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
    }
    
    //public Set<Point> getListFavorites(){return listFavorites;}
    //public List<Point> getListHistory(){return listHistory;}
    
    /**
     * 
     * public void addToFavorite(Point p){
    	listFavorites.add(p);
	}
    
    public void addToHistory(Point p){
    	if(listHistory.contains(p)) {
    		return;
    	}
    	
    	listHistory.add(p);
    	
    	if(listHistory.size() > max) {
    		removeFromHistory(listHistory.get(0));
    	}
    	
	}
    
    public void removeFromFavorite(Point p){
    	if(listFavorites.contains(p)) {
    		listFavorites.remove(p);
    	}
	}
    
    public void removeFromHistory(Point p){
    	if(listHistory.contains(p)) {
    		listHistory.remove(p);
    	}
	}
     */
 
}