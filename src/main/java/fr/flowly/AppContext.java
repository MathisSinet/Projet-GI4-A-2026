package fr.flowly;

import fr.flowly.geometry.Point;
import fr.flowly.user.UserDatabase;
import fr.flowly.core.MapManager;

/**
 * Class representing the current context of the app, exposed to controllers
 */
public class AppContext {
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
        // TODO define correct values based on Tokyo
        this.mapManager = new MapManager(new Point(0, 0), new Point(0, 0));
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
