package fr.flowly.user;

/**
 * Global session manager for the Flowly application (Singleton).
 * It keeps the currently logged-in user in memory
 * and makes that information accessible from any JavaFX controller.
 */
public class SessionManager {

    /** L'instance unique et partagée de la session. */
    private static SessionManager instance;

    /** L'utilisateur actuellement connecté (null si c'est un visiteur anonyme). */
    private Account currentUser;

    /**
     * Private constructor to prevent creating multiple sessions.
     * The application starts without a user (guest mode).
     */
    private SessionManager() {
        this.currentUser = null;
    }

    /**
     * Global access point for the session.
     * Ensures that only a single SessionManager instance is created.
     * @return The single SessionManager instance.
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * Logs a user into the global session.
     * @param account The account of the user (Tourist or Manager) who is logging in.
     */
    public void loginUser(Account account) {
        this.currentUser = account;
        System.out.println("SessionManager : Utilisateur '" + account.getUsername() + "' connecté.");
    }

    /**
     * Logs out the current user and returns the application to guest mode.
     */
    public void logoutUser() {
        this.currentUser = null;
        System.out.println("SessionManager : Utilisateur déconnecté.");
    }

    /**
     * Retrieves the currently logged-in user account.
     * @return The user's Account object, or null if no user is logged in.
     */
    public Account getCurrentUser() {
        return this.currentUser;
    }

    /**
     * Checks whether a user is currently connected to the application.
     * @return true if an account is active in the session, false if it is a guest.
     */
    public boolean isUserConnected() {
        return this.currentUser != null;
    }

    public boolean isTouristConnected() {
        return isUserConnected() && (getCurrentUser() instanceof Tourist);
    }

    public boolean isManagerConnected() {
        return isUserConnected() && (getCurrentUser() instanceof Manager);
    }

    public boolean isAdminConnected() {
        return isUserConnected() && getCurrentUser().getUsername().equals("admin");
    }

    public Tourist getTourist() {
        if (isTouristConnected()) {
            return (Tourist) getCurrentUser();
        }
        return null;
    }

    public Manager getManager() {
        if (isManagerConnected()) {
            return (Manager) getCurrentUser();
        }
        return null;
    }
}