package fr.flowly.user;

import java.io.File;

/**
 * Représente un compte de type Gestionnaire (Manager).
 * Un gestionnaire possède des sites touristiques
 */
public class Manager extends Account {
	/**
     * Le type d'entité à laquelle appartient le gestionnaire.
     */
    private ManagerType type;
    
    /**
     * Constructeur d'un compte Manager.
     * @param id L'identifiant unique du gestionnaire.
     * @param username Le nom d'utilisateur.
     * @param pwd Le mot de passe (sera automatiquement haché).
     * @param email L'adresse email.
     * @param type Le type d'organisation du gestionnaire (MUNICIPALITY, BUSINESS, STATE).
     * @throws InvalidPasswordException 
     */
    public Manager(int id, String username, String pwd, String email, ManagerType type) throws InvalidPasswordException{
        super(id, username, pwd, email);
        this.type = type;
    }
    
    /**
     * Récupère le type d'organisation du gestionnaire.
     * @return Le type d'organisation (ManagerType) auquel le gestionnaire est rattaché.
     */
    public ManagerType getType() { return type; }
    
    /**
     * Ajoute un nouveau site touristique ou point d'intérêt sur la carte de l'application.
     * (Logique métier à implémenter).
     */
    public void addSite() { }

    /**
     * Supprime un site touristique existant de la base de données et de la carte.
     * (Logique métier à implémenter).
     */
    public void removeSite(){ }
    
    /**
     * Modifie les coordonnées géographiques d'un site touristique existant pour le déplacer sur la carte.
     * (Logique métier à implémenter).
     */
    public void moveSite() { }
    
    /**
     * Importe un ensemble de sites touristiques en masse à partir d'un fichier de données externe.
     * @param file Le fichier source contenant les données des sites (ex: CSV, JSON, XML).
     */
    public void importSites(File file) {}
    
    /**
     * Exporte la carte actuelle et l'ensemble de ses sites sous la forme d'un fichier binaire.
     * Utile pour les sauvegardes ou les transferts de données optimisés.
     * @param path Le chemin d'accès local ou réseau où le fichier binaire sera généré.
     */
    public void exportMapBinary(String path) {}
    
}