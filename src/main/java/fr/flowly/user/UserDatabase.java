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

public class UserDatabase {
    private static final String FILE_PATH = "users.json";
    private final Gson gson;
    private DatabaseWrapper data;

    // Classe interne permettant de regrouper les deux listes.
    private static class DatabaseWrapper {
        List<Tourist> tourists = new ArrayList<>();
        List<Manager> managers = new ArrayList<>();
    }
    
    public UserDatabase() {
        this.gson = new GsonBuilder().create();
        this.data = loadData();
    }

    //fonction de lecture 
    private DatabaseWrapper loadData() {
    	// On crée un objet File qui pointe vers users.json
        File file = new File(FILE_PATH);
        //Si le fichier n'existe pas, on s'arrête là et on retourne un conteneur vide
        if (!file.exists()) {
            return new DatabaseWrapper();
        }
        //Ouvre le fichier
        try (Reader reader = new FileReader(file)) {
        	/* Javadoc de Gson (permet de transformer du java en json et inversement)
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

 // Fonction d'écriture avec formatage personnalisé (1 compte = 1 ligne)
    private void saveData() {
        try (Writer writer = new FileWriter(FILE_PATH)) {
            writer.write("{\n"); // Ouvre l'objet global
            
            // --- SECTION TOURISTES ---
            writer.write("  \"tourists\": [\n");
            for (int i = 0; i < data.tourists.size(); i++) {
                // Gson transforme le touriste en une seule ligne compacte
                writer.write("    " + gson.toJson(data.tourists.get(i)));
                
                // Ajoute une virgule s'il y a un utilisateur suivant
                if (i < data.tourists.size() - 1) {
                    writer.write(",");
                }
                writer.write("\n"); // Retour à la ligne pour le prochain compte
            }
            writer.write("  ],\n");
            
            // --- SECTION MANAGERS ---
            writer.write("  \"managers\": [\n");
            for (int i = 0; i < data.managers.size(); i++) {
                writer.write("    " + gson.toJson(data.managers.get(i)));
                
                if (i < data.managers.size() - 1) {
                    writer.write(",");
                }
                writer.write("\n");
            }
            writer.write("  ]\n");
            
            writer.write("}"); // Ferme l'objet global
            
        } catch (IOException e) {
            System.err.println("Erreur d'écriture dans la BDD : " + e.getMessage());
        }
    }
    
    public boolean usernameExists(String username) {
        for (Account acc : getAllAccounts()) {
            if (acc.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }
    
    public int generateNextId() {
        int maxId = 0;
        for (Account acc : getAllAccounts()) {
            if (acc.getId() > maxId) {
                maxId = acc.getId();
            }
        }
        return maxId + 1; // Renvoie le plus grand ID existant + 1
    }
    
    // Ajout dans la BDD
    public void addTourist(Tourist tourist) {
        if (usernameExists(tourist.getUsername())) {
            throw new IllegalArgumentException("Le nom d'utilisateur existe déjà !");
        }
        data.tourists.add(tourist);
        saveData();
    }

    public void addManager(Manager manager) {
        if (usernameExists(manager.getUsername())) {
            throw new IllegalArgumentException("Le nom d'utilisateur existe déjà !");
        }
        data.managers.add(manager);
        saveData();
    }

    // Met à jour la base de données (à appeler après une modification de profil/mot de passe)
    public void updateAccount() {
        saveData(); // Réécrit le JSON avec les objets actuellement en mémoire
    }
    
    // retirer de la BDD
    public void removeTourist(Tourist tourist) {
        data.tourists.remove(tourist);
        saveData();
    }

    public void removeManager(Manager manager) {
        data.managers.remove(manager);
        saveData();
    }

    // getter des listes 
    public List<Tourist> getTourists() {
        return data.tourists;
    }

    public List<Manager> getManagers() {
        return data.managers;
    }
    
    //Fusionne les listes en une seule
    public List<Account> getAllAccounts() {
        List<Account> allAccounts = new ArrayList<>();
        allAccounts.addAll(data.tourists);
        allAccounts.addAll(data.managers);
        return allAccounts;
    }

    // --- SYSTÈME D'AUTHENTIFICATION ---
    public Account authenticate(String username, String pwd) {
        for (Account account : getAllAccounts()) {
            // On utilise la méthode login() déjà présente dans votre classe Account !
            if (account.login(username, pwd)) {
                return account;
            }
        }
        return null; // Aucun compte correspondant trouvé
    }
}