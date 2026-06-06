package fr.flowly;

import fr.flowly.geometry.Point;
import fr.flowly.user.UserDatabase;
import fr.flowly.core.MapManager;

/**
 * Class representing the current context of the app, exposed to controllers
 */
public class AppContext {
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
     * Navigation manager
     */
    private NavigationManager navigationManager;

    /**
     * Initializes the context of the app
     */
    public AppContext() {
        this.db = new UserDatabase();
        this.mapManager = new MapManager(new Point(139.69, 35.57), new Point(139.95 - 139.69, 35.77 - 35.57));
        try { 
            mapManager.bulkImportSites(DEFAULT_SITES); 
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
}
