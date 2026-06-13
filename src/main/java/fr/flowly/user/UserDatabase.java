package fr.flowly.user;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Main manager for the Flowly user database.
 * This class stores accounts (Tourists and Managers) in a local JSON file (users.json).
 * It handles loading, writing with optimized formatting (one account per line),
 * authentication, ID generation, and duplicate prevention.
 */
public class UserDatabase {
	/**
     * Path to the local database file.
     */
    private static final String FILE_PATH = "users.json";
    
    /**
     * Gson instance configured for serialization and deserialization.
     */
    private final Gson gson;
    
    /**
     * Structure containing all data loaded into memory.
     */
    private DatabaseWrapper data;

    /**
     * Internal class (Data Transfer Object) used as a container structure for the JSON file.
     * It allows Gson to separate and correctly organize the different account types.
     */
    private static class DatabaseWrapper {
        /**
         * List of tourists
         */
        List<Tourist> tourists = new ArrayList<>();
        /**
         * List of managers
         */
        List<Manager> managers = new ArrayList<>();
    }

    /**
     * Maps the tourist id to the tourist reference
     */
    private final Map<Integer, Tourist> touristMap;
    /**
     * Maps the manager id to the manager reference
     */
    private final Map<Integer, Manager> managerMap;
    
    /**
     * Database constructor.
     * Initializes the Gson tool and immediately loads existing data
     * from the local file into memory.
     */
    public UserDatabase() {
        this.gson = new GsonBuilder().create();
        this.data = loadData();
        this.touristMap = new HashMap<>();
        this.managerMap = new HashMap<>();
        for (Tourist tourist: data.tourists) {
            touristMap.put(tourist.getId(), tourist);
        }
        for (Manager manager: data.managers) {
            managerMap.put(manager.getId(), manager);
        }
    }

    /**
     * Reads and deserializes the JSON file (users.json) into application memory.
     * If the file does not exist or is unreadable, it creates an empty default structure.
     * @return The DatabaseWrapper object containing the user lists.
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
     * Writes the currently loaded data to the local JSON file.
     * Uses a custom hybrid formatting style (JSON-Lines).
     * Each user account is condensed to a single line for readability.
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
     * Checks whether a username is already assigned to an existing account.
     * The check is case-insensitive.
     * @param username The username to test.
     * @return true if the username is already taken, false if it is available.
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
     * Automatically computes and generates the next available identifier (ID).
     * This method ensures that no two users share the same ID.
     * @return The next available ID (largest existing ID + 1).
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
     * Adds a new Tourist account to the database and saves the file.
     * @param tourist The Tourist object to register.
     * @throws UsernameExistsException If the chosen username is already in use.
     */
    public void addTourist(Tourist tourist) 
    throws UsernameExistsException {
        if (usernameExists(tourist.getUsername())) {
            throw new UsernameExistsException("An account already exists with that username");
        }
        data.tourists.add(tourist);
        touristMap.put(tourist.getId(), tourist);
        saveData();
    }
    
    /**
     * Adds a new Manager account to the database and saves the file.
     * @param manager The Manager object to register.
     * @throws UsernameExistsException If the chosen username is already in use.
     */
    public void addManager(Manager manager) 
    throws UsernameExistsException {
        if (usernameExists(manager.getUsername())) {
            throw new UsernameExistsException("An account already exists with that username");
        }
        data.managers.add(manager);
        managerMap.put(manager.getId(), manager);
        saveData();
    }

    /**
     * Adds a site to the navigation history of a tourist and saves the change
     * @param touristId id of the tourist
     * @param siteId id of the site to add to the history
     */
    public void addHistoryForTourist(int touristId, int siteId) {
        if (touristMap.containsKey(touristId)) {
            touristMap.get(touristId).addToHistory(siteId);
        }
        saveData();
    }

    /**
     * Forces the data currently in memory to be rewritten to the JSON file.
     * Must be called after any account changes (such as password or email updates) to persist the change.
     */
    public void updateAccount() {
        saveData();
    }
    
    /**
     * Permanently removes a Tourist from the database and updates the file.
     * Removal is based on the equals() method (via account ID).
     * @param tourist The Tourist account to remove.
     */
    public void removeTourist(Tourist tourist) {
        data.tourists.remove(tourist);
        touristMap.remove(tourist.getId());
        saveData();
    }

    /**
     * Permanently removes a Manager from the database and updates the file.
     * Removal is based on the equals() method (via account ID).
     * @param manager The Manager account to remove.
     */
    public void removeManager(Manager manager) {
        data.managers.remove(manager);
        managerMap.remove(manager.getId());
        saveData();
    }

    /**
     * Retrieves the list of all registered tourists.
     * @return A list containing Tourist objects.
     */
    public List<Tourist> getTourists() {
        return data.tourists;
    }

    /**
     * Retrieves the list of all registered managers.
     * @return A list containing Manager objects.
     */
    public List<Manager> getManagers() {
        return data.managers;
    }

    /**
     * Returns a mapping between the tourist ids and the tourists
     * @return a mapping between the tourist ids and the tourists
     */
    public Map<Integer, Tourist> getTouristMap() {
        return touristMap;
    }

    /**
     * Returns a mapping between the manager ids and the managers
     * @return a mapping between the manager ids and the managers
     */
    public Map<Integer, Manager> getManagerMap() {
        return managerMap;
    }
    
    /**
     * Merges tourist and manager lists to return all users.
     * @return A polymorphic list containing all Account objects in the application.
     */
    public List<Account> getAllAccounts() {
        List<Account> allAccounts = new ArrayList<>();
        allAccounts.addAll(data.tourists);
        allAccounts.addAll(data.managers);
        return allAccounts;
    }

    /**
     * Core authentication process.
     * Scans the database to find an account matching the entered credentials.
     * @param username The entered username.
     * @param pwd The entered plain-text password.
     * @return The authenticated Account instance if successful, or null if the credentials are incorrect.
     */
    public Account authenticate(String username, String pwd) {
        // I do this because this is a dev environnement
        if (username.equals("admin") && pwd.equals("admin")) {
            try {
                return new Manager(9999, "admin", "Admin111111@@", "admin@flowly.fr", ManagerType.MUNICIPALITY);
            }
            catch (InvalidPasswordException e) {
                
            }
        }
        for (Account account : getAllAccounts()) {
            if (account.login(username, pwd)) {
                return account;
            }
        }
        return null;
    }
}