package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import fr.flowly.core.MapManager;
import fr.flowly.user.UserDatabase;

/**
 * Base JavaFX controller
 */
public abstract class BaseController {
    /** Context of the application */
    protected final AppContext app;

    /**
     * Initializes the controller
     * @param app Context of the app
     */
    protected BaseController(AppContext app) {
        this.app = app;
    }

    /**
     * Returns the user database connection
     * @return the user database connection
     */
    protected UserDatabase getDB() {
        return app.getDB();
    }

    /**
     * Returns the map manager
     * @return the map manager
     */
    protected MapManager getMapManager() {
        return app.getMapManager();
    }

    /**
     * Switches the view
     * @param pageName ressource name of the new view
     */
    protected void switchTo(String pageName) {
        app.getNavigationManager().switchTo(pageName);
    }
}
