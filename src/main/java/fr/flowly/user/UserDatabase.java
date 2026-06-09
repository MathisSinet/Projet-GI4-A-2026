package fr.flowly.user;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Gestionnaire principal de la base de données utilisateurs de l'application Flowly.
 * Cette classe met les comptes (Touristes et Managers) dans un fichier JSON local (users.json). 
 * Elle gère le chargement, l'écriture avec un formatage optimisé (un compte par ligne),
 * l'authentification, la génération d'identifiants et la prévention des doublons.
 */
public class UserDatabase {
	/**
     * Chemin vers le fichier local de la base de données.
     */
    private static final String FILE_PATH = "users.json";
    
    /**
     * Instance de Gson configurée pour la sérialisation et désérialisation.
     */
    private final Gson gson;
    
    /**
     * Structure contenant l'ensemble des données chargées en mémoire vive.
     */
    private DatabaseWrapper data;

    /**
     * Classe interne (Data Transfer Object) servant de structure conteneur pour le fichier JSON.
     * Elle permet à Gson de séparer et d'organiser correctement les différents types de comptes.
     */
    private static class DatabaseWrapper {
        List<Tourist> tourists = new ArrayList<>();
        List<Manager> managers = new ArrayList<>();
    }
    
    /**
     * Constructeur de la base de données.
     * Initialise l'outil Gson et charge immédiatement les données existantes 
     * depuis le fichier local vers la mémoire vive.
     */
    public UserDatabase() {
        this.gson = new GsonBuilder().create();
        this.data = loadData();
    }

    /**
     * Lit et désérialise le contenu du fichier JSON (users.json) vers la mémoire de l'application.
     * Si le fichier n'existe pas ou est illisible, crée une structure vide par défaut.
     * * @return L'objet DatabaseWrapper contenant les listes d'utilisateurs.
     */
    private DatabaseWrapper loadData() {
    	// On crée un objet File qui pointe vers users.json
        File file = new File(FILE_PATH);
        //Si le fichier n'existe pas, on s'arrête là et on retourne un conteneur vide
        if (!file.exists()) {
            return new DatabaseWrapper();
        }
        //Ouvre le fichier
        try (Reader reader = new FileReader(file)) {
        	/** Javadoc de Gson (permet de transformer du java en json et inversement)
        	 * fromJson(java.io.Reader json, java.lang.Class<T> classOfT)
        	 * This method deserializes the Json read from the specified reader into an object of the specified class.
        	 */
            DatabaseWrapper loadedData = gson.fromJson(reader, DatabaseWrapper.class);
            
            return loadedData != null ? loadedData : new DatabaseWrapper();
        } catch (IOException e) {
            System.err.println("Erreur de lecture de la BDD : " + e.getMessage());
            return new DatabaseWrapper();
        }
    }
    
    /**
     * Écrit les données actuellement en mémoire vers le fichier JSON local.
     * Utilise un formatage personnalisé hybride (JSON-Lines)
     * Chaque compte utilisateur est condensé sur une seule ligne pour faciliter la lisibilité.
     */
    private void saveData() {
        try (Writer writer = new FileWriter(FILE_PATH)) {
        	
        	// Ouvre l'objet global
            writer.write("{\n"); 
            
            //Section tourists
            writer.write("  \"tourists\": [\n");
            for (int i = 0; i < data.tourists.size(); i++) {
                // Gson transforme le touriste en une seule ligne compacte
                writer.write("    " + gson.toJson(data.tourists.get(i)));
                // Ajoute une virgule s'il y a un utilisateur suivant
                if (i < data.tourists.size() - 1) {
                    writer.write(",");
                }
                // Retour à la ligne pour le prochain compte
                writer.write("\n"); 
            }
            writer.write("  ],\n");
            
            //Section managers
            writer.write("  \"managers\": [\n");
            for (int i = 0; i < data.managers.size(); i++) {
            	// Gson transforme le manager en une seule ligne compacte
                writer.write("    " + gson.toJson(data.managers.get(i)));
             // Ajoute une virgule s'il y a un utilisateur suivant
                if (i < data.managers.size() - 1) {
                    writer.write(",");
                }
                writer.write("\n");
            }
            // Retour à la ligne pour le prochain compte
            writer.write("  ]\n");
         
            // Ferme l'objet global
            writer.write("}"); 
            
        } catch (IOException e) {
            System.err.println("Erreur d'écriture dans la BDD : " + e.getMessage());
        }
    }
    
    /**
     * Vérifie si un nom d'utilisateur est déjà attribué à un compte existant.
     * La vérification est insensible à la casse.
     * * @param username Le nom d'utilisateur à tester.
     * @return true si le nom d'utilisateur est déjà pris, false s'il est disponible.
     */
    public boolean usernameExists(String username) {
        for (Account acc : getAllAccounts()) {
            if (acc.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Calcule et génère de manière automatique le prochain identifiant (ID) disponible.
     * Cette méthode garantit qu'aucun utilisateur n'aura le même identifiant.
     * * @return Le prochain ID libre (Le plus grand ID existant + 1).
     */
    public int generateNextId() {
        int maxId = 0;
        for (Account acc : getAllAccounts()) {
            if (acc.getId() > maxId) {
                maxId = acc.getId();
            }
        }
        return maxId + 1;
    }

    /**
     * Ajoute un nouveau compte Touriste à la base de données et sauvegarde le fichier.
     * * @param tourist L'objet Touriste à enregistrer.
     * @throws IllegalArgumentException Si le nom d'utilisateur choisi est déjà utilisé.
     */
    public void addTourist(Tourist tourist) {
        if (usernameExists(tourist.getUsername())) {
            throw new IllegalArgumentException("Le nom d'utilisateur existe déjà !");
        }
        data.tourists.add(tourist);
        saveData();
    }
    
    /**
     * Ajoute un nouveau compte Gestionnaire (Manager) à la base de données et sauvegarde le fichier.
     * * @param manager L'objet Manager à enregistrer.
     * @throws IllegalArgumentException Si le nom d'utilisateur choisi est déjà utilisé.
     */
    public void addManager(Manager manager) {
        if (usernameExists(manager.getUsername())) {
            throw new IllegalArgumentException("Le nom d'utilisateur existe déjà !");
        }
        data.managers.add(manager);
        saveData();
    }

    /**
     * Force la réécriture immédiate des données de la mémoire vers le fichier JSON.
     * Doit être impérativement appelée après toute modification des informations 
     * d'un compte (comme un changement de mot de passe ou d'email) pour rendre le changement persistant.
     */
    public void updateAccount() {
        saveData(); // Réécrit le JSON avec les objets actuellement en mémoire
    }
    
    /**
     * Supprime définitivement un Touriste de la base de données et met à jour le fichier.
     * La suppression se base sur la méthode equals() (via l'ID du compte).
     * * @param tourist Le compte Touriste à supprimer.
     */
    public void removeTourist(Tourist tourist) {
        data.tourists.remove(tourist);
        saveData();
    }

    /**
     * Supprime définitivement un Gestionnaire de la base de données et met à jour le fichier.
     * La suppression se base sur la méthode equals() (via l'ID du compte).
     * * @param manager Le compte Manager à supprimer.
     */
    public void removeManager(Manager manager) {
        data.managers.remove(manager);
        saveData();
    }

    /**
     * Récupère la liste de tous les touristes inscrits.
     * * @return Une liste contenant les objets Tourist.
     */
    public List<Tourist> getTourists() {
        return data.tourists;
    }

    /**
     * Récupère la liste de tous les gestionnaires inscrits.
     * * @return Une liste contenant les objets Manager.
     */
    public List<Manager> getManagers() {
        return data.managers;
    }
    
    /**
     * Fusionne les listes des touristes et des managers pour renvoyer l'intégralité des utilisateurs.
     * * @return Une liste polymorphique contenant tous les comptes (Account) de l'application.
     */
    public List<Account> getAllAccounts() {
        List<Account> allAccounts = new ArrayList<>();
        allAccounts.addAll(data.tourists);
        allAccounts.addAll(data.managers);
        return allAccounts;
    }

    /**
     * Processus central d'authentification.
     * Parcourt la base de données pour trouver un compte correspondant aux identifiants saisis.
     * * @param username Le nom d'utilisateur saisi.
     * @param pwd Le mot de passe en clair saisi.
     * @return L'instance du compte (Account) connecté si succès, ou null si les identifiants sont incorrects.
     */
    public Account authenticate(String username, String pwd) {
        for (Account account : getAllAccounts()) {
            if (account.login(username, pwd)) {
                return account;
            }
        }
        return null;
    }
}