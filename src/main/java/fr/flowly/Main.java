/**
 * This file is a test for database functions
 * It should be removed before the end of the project
 */


package fr.flowly;

import fr.flowly.user.Account;
import fr.flowly.user.InvalidPasswordException;
import fr.flowly.user.Manager;
import fr.flowly.user.ManagerType;
import fr.flowly.user.Tourist;
import fr.flowly.user.UserDatabase;

public class Main {

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   DÉMARRAGE DU BANQUET DE TESTS (2026)  ");
        System.out.println("=========================================\n");

        // 1. Initialisation de la BDD
        UserDatabase db = new UserDatabase();

        // --- TEST 1 : VALIDATION DES MOTS DE PASSE (REGEX) ---
        System.out.println("--- TEST 1 : Validation de la robustesse des mots de passe ---");
        try {
            System.out.println("Tentative de création d'un touriste avec un mot de passe trop simple ('123')...");
            new Tourist(99, "Tricheur", "123", "trich@mail.com");
        } catch (InvalidPasswordException e) {
            System.out.println("✅ Succès du test : L'application a bien bloqué le mot de passe. Erreur : " + e.getMessage());
        }

        // --- TEST 2 : INJECTION DE DONNÉES CONFORMES ---
        System.out.println("\n--- TEST 2 : Ajout de comptes valides ---");
        // On ne remplit la base que si elle est vide pour pouvoir tester sereinement
        if (db.getAllAccounts().isEmpty()) {
            try {
                Tourist t1 = new Tourist(1, "AliceTourist", "Mdp@12345", "alice@mail.com");
                db.addTourist(t1);
                System.out.println("✅ Touriste 'AliceTourist' ajouté.");

                Manager m1 = new Manager(2, "MairieParis", "Admin@45678", "contact@paris.fr", ManagerType.MUNICIPALITY);
                db.addManager(m1);
                System.out.println("✅ Manager 'MairieParis' ajouté.");
            } catch (Exception e) {
                System.out.println("❌ Échec inattendu lors de la création : " + e.getMessage());
            }
        } else {
            System.out.println("ℹ️ La base contient déjà des données. Passons à la suite.");
        }

        // --- TEST 3 : SÉCURITÉ DES DOUBLONS (UNICITÉ USERNAME) ---
        System.out.println("\n--- TEST 3 : Tentative d'injection d'un doublon ---");
        try {
            System.out.println("Tentative d'inscription d'un autre touriste avec le username 'alicetourist' (insensible à la casse)...");
            Tourist doublon = new Tourist(3, "alicetourist", "Mdp@98765", "autre@mail.com");
            db.addTourist(doublon);
            System.out.println("❌ Échec du test : Le doublon a été accepté !");
        } catch (Exception e) {
            System.out.println("✅ Succès du test : Le doublon a été rejeté ! Erreur : " + e.getMessage());
        }

        // --- TEST 4 : AUTHENTIFICATION (ARGON2) ---
        System.out.println("\n--- TEST 4 : Vérification de l'authentification ---");
        System.out.println("Connexion d'Alice avec le BON mot de passe...");
        Account loggedAlice = db.authenticate("AliceTourist", "Mdp@12345");
        if (loggedAlice != null) {
            System.out.println("✅ Connexion réussie pour " + loggedAlice.getUsername());
        } else {
            System.out.println("❌ Échec : Impossible de connecter Alice.");
        }

        System.out.println("Connexion d'Alice avec un MAUVAIS mot de passe...");
        Account fakeAlice = db.authenticate("AliceTourist", "MauvaisMdp123");
        if (fakeAlice == null) {
            System.out.println("✅ Succès du test : La connexion a bien été refusée.");
        } else {
            System.out.println("❌ Échec du test : Un mauvais mot de passe a permis de se connecter !");
        }

        // --- TEST 5 : MODIFICATION ET PERSISTANCE ---
        System.out.println("\n--- TEST 5 : Changement de mot de passe et persistance ---");
        Account loggedManager = db.authenticate("MairieParis", "Admin@45678");
        if (loggedManager != null) {
            try {
                System.out.println("Changement du mot de passe de MairieParis pour 'NewAdmin@2026'...");
                loggedManager.changePwd("Admin@45678", "NewAdmin@2026");
                
                // IMPORTANT : On sauvegarde le changement dans le fichier JSON !
                db.updateAccount();
                System.out.println("Sauvegarde effectuée dans le JSON.");

                // On tente de se reconnecter immédiatement avec le NOUVEAU mot de passe
                System.out.println("Vérification : Nouvelle tentative de connexion...");
                Account checkNewPwd = db.authenticate("MairieParis", "NewAdmin@2026");
                if (checkNewPwd != null) {
                    System.out.println("✅ Succès : Connexion validée avec le nouveau mot de passe haché !");
                } else {
                    System.out.println("❌ Échec : Le nouveau mot de passe n'est pas reconnu.");
                }
            } catch (Exception e) {
                System.out.println("❌ Erreur pendant le changement : " + e.getMessage());
            }
        }

        // --- TEST 6 : SUPPRESSION GRÂCE AU NOUVEL EQUALS() ---
        System.out.println("\n--- TEST 6 : Suppression avec un objet recréé (Validation de equals) ---");
        // On crée un faux objet à la volée qui a juste le même ID qu'Alice (ID = 1)
        System.out.println("Création d'une instance temporaire ciblant l'ID 1 d'Alice...");
        Tourist fakeObjectForDeletion;
        try {
            fakeObjectForDeletion = new Tourist(1, "FauxNom", "Mdp@11111", "faux@mail.com");
        }
        catch (InvalidPasswordException e) {
            throw new RuntimeException(e);
        };

        System.out.println("Nombre de touristes avant suppression : " + db.getTourists().size());
        db.removeTourist(fakeObjectForDeletion); // Devrait supprimer Alice grâce au equals() basé sur l'ID !
        System.out.println("Nombre de touristes après suppression : " + db.getTourists().size());

        if (db.authenticate("AliceTourist", "Mdp@12345") == null) {
            System.out.println("✅ Succès : Alice a bien été rayée de la base de données !");
        } else {
            System.out.println("❌ Échec : Alice est toujours présente en BDD.");
        }

        System.out.println("\n=========================================");
        System.out.println("          FIN DES TESTS DE LA BDD         ");
        System.out.println("=========================================");
    }
}