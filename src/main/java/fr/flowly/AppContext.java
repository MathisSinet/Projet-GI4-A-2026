package fr.flowly;

import fr.flowly.geometry.Point;
import fr.flowly.user.UserDatabase;
import fr.flowly.core.MapManager;

public class AppContext {
    private final UserDatabase db;
    // TODO define correct values based on Tokyo
    private final MapManager mapManager;

    private NavigationManager navigationManager;

    public AppContext() {
        this.db = new UserDatabase();
        this.mapManager = new MapManager(new Point(0, 0), new Point(0, 0));
    }

    public UserDatabase getDB() {
        return db;
    }

    public MapManager getMapManager() {
        return mapManager;
    }

    public NavigationManager getNavigationManager() {
        return navigationManager;
    }

    public void setNavigationManager(NavigationManager navigationManager) {
        this.navigationManager = navigationManager;
    }
}
