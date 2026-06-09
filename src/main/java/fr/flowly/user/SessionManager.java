package fr.flowly.user;

/**
 * Gestionnaire de session global pour l'application Flowly (Singleton).
 * Il permet de conserver en mémoire l'utilisateur actuellement connecté 
 * et de rendre cette information accessible depuis n'importe quel contrôleur JavaFX.
 */
public class SessionManager {

    /** L'instance unique et partagée de la session. */
    private static SessionManager instance;

    /** L'utilisateur actuellement connecté (null si c'est un visiteur anonyme). */
    private Account currentUser;

    /**
     * Constructeur privé pour empêcher la création de multiples sessions.
     * On démarre l'application sans utilisateur (mode visiteur).
     */
    private SessionManager() {
        this.currentUser = null;
    }

    /**
     * Point d'accès global à la session.
     * S'assure qu'une seule instance de SessionManager est créée.
     * * @return L'instance unique du SessionManager.
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * Connecte un utilisateur à la session globale.
     * * @param account Le compte de l'utilisateur (Tourist ou Manager) qui vient de se connecter.
     */
    public void loginUser(Account account) {
        this.currentUser = account;
        System.out.println("SessionManager : Utilisateur '" + account.getUsername() + "' connecté.");
    }

    /**
     * Déconnecte l'utilisateur actuel et repasse l'application en mode visiteur.
     */
    public void logoutUser() {
        this.currentUser = null;
        System.out.println("SessionManager : Utilisateur déconnecté.");
    }

    /**
     * Récupère le compte de l'utilisateur actuellement connecté.
     * * @return L'objet Account de l'utilisateur, ou null s'il n'y a personne.
     */
    public Account getCurrentUser() {
        return this.currentUser;
    }

    /**
     * Vérifie si un utilisateur est actuellement connecté à l'application.
     * * @return true si un compte est actif en session, false si c'est un visiteur.
     */
    public boolean isUserConnected() {
        return this.currentUser != null;
    }
}