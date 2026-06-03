package fr.flowly.user;

import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;

import fr.flowly.geometry.Point;


public class Tourist extends Account {
	
	// Gson et javaFX problème ?
	//private Set<Point> listFavorites = new HashSet<>();
	//private List<Point> listHistory = new ArrayList<>();
	//private static int max = 10;
	
    public Tourist(int id, String username, String pwd, String email){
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

    public void calculateDensityAwareRoute() {
        System.out.println("Calcul d'un trajet évitant la foule " + username);
    }
 
}