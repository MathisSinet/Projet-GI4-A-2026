package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import fr.flowly.core.MapManager;
import fr.flowly.user.UserDatabase;

public abstract class BaseController {
    private final AppContext app;

    protected BaseController(AppContext app) {
        this.app = app;
    }

    protected UserDatabase getDB() {
        return app.getDB();
    }

    protected MapManager getMapManager() {
        return app.getMapManager();
    }

    protected void switchTo(String pageName) {
        app.getNavigationManager().switchTo(pageName);
    }
}
