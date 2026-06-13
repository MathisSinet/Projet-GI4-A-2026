package fr.flowly;

import fr.flowly.geometry.Point;
import fr.flowly.user.SessionManager;
import fr.flowly.user.UserDatabase;
import fr.flowly.core.MapManager;

/**
 * Class representing the current context of the app, exposed to controllers
 */
public class AppContext {
    /**
     * Default path from which sites are automatically imported when the app starts
     */
    private final static String DEFAULT_SITES = "data/defaultsites.csv";

    /**
     * Instance of the user database connection
     */
    private final UserDatabase db;
    /**
     * Map manager
     */
    private final MapManager mapManager;
    /**
     * Session manager
     */
    private final SessionManager sessionManager;
    /**
     * Navigation manager
     */
    private NavigationManager navigationManager;

    /**
     * Name of the site to center on after switching to the map
     */
    private String centerMapSearchQuery;

    /**
     * Initializes the context of the app
     */
    public AppContext() {
        this.db = new UserDatabase();
        this.mapManager = new MapManager(new Point(135.68, 34.95), new Point(0.18, 0.12));
        this.sessionManager = SessionManager.getInstance();
        try { 
            mapManager.bulkImportSites(DEFAULT_SITES);
            mapManager.addRandomTourists(1000);
            mapManager.addTourists(db.getTourists());
        }
        catch (java.io.IOException e) { 
            System.err.println("Could not import default sites:");
            e.printStackTrace();
        }
    }

    /**
     * Returns the instance of the user database connection
     * @return the user database connection
     */
    public UserDatabase getDB() {
        return db;
    }

    /**
     * Returns the map manager
     * @return the map manager
     */
    public MapManager getMapManager() {
        return mapManager;
    }

    /**
     * Returns the session manager
     * @return the session manager
     */
    public SessionManager getSessionManager() {
        return sessionManager;
    }

    /**
     * Returns the navigation manager
     * @return the navigation manager
     */
    public NavigationManager getNavigationManager() {
        return navigationManager;
    }

    /**
     * Sets the navigation manager
     * @param navigationManager the navigation manager
     */
    public void setNavigationManager(NavigationManager navigationManager) {
        this.navigationManager = navigationManager;
    }

    /**
     * Returns the pending history search query for centering the map.
     * @return the pending map search query
     */
    public String getCenterMapSearchQuery() {
        return centerMapSearchQuery;
    }

    /**
     * Stores a pending history search query for centering the map.
     * @param centerMapSearchQuery the query to center on
     */
    public void setCenterMapSearchQuery(String centerMapSearchQuery) {
        this.centerMapSearchQuery = centerMapSearchQuery;
    }
}
