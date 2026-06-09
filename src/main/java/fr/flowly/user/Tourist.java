package fr.flowly.user;

import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;

import fr.flowly.geometry.Point;

/**
 * Représente un compte de type Touriste.
 * Un touriste peut gérer des favoris, un historique de navigation 
 */
public class Tourist extends Account {
	
	//private Set<Point> listFavorites = new HashSet<>();
	//private List<Point> listHistory = new ArrayList<>();
	//private static int max = 10;
	
	/**
     * Constructeur d'un compte Touriste.
     * * @param id L'identifiant unique du touriste.
     * @param username Le nom d'utilisateur.
     * @param pwd Le mot de passe (sera haché).
     * @param email L'adresse email.
	 * @throws InvalidPasswordException 
     */
    public Tourist(int id, String username, String pwd, String email) throws InvalidPasswordException{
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
    
    /**
     * Calcule et affiche un itinéraire intelligent conçu pour éviter les zones 
     * à forte densité de population.
     * Cette fonctionnalité est exclusive aux utilisateurs de type Touriste.
     */
    public void calculateDensityAwareRoute() {
        System.out.println("Calcul d'un trajet évitant la foule " + username);
    }
 
}