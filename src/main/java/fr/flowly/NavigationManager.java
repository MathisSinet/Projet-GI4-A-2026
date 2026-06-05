package fr.flowly;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;

/**
 * Class that manages navigation between the different views of the app
 */
public class NavigationManager {
    /** Stage of the app */
    private final Stage stage;
    /** Context of the app that should be exposed to controllers */
    private final AppContext app;

    /**
     * Initializes a new navigation manager
     * @param stage Stage of the app
     * @param app Context of the app that should be exposed to controllers
     */
    public NavigationManager(Stage stage, AppContext app) {
        this.stage = stage;
        this.app = app;
        this.app.setNavigationManager(this);
    }

    /**
     * Switches the view
     * @param pageName ressource name of the new view
     */
    public void switchTo(String pageName) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(pageName));

            loader.setControllerFactory(type -> {
                try {
                    return type.getConstructor(AppContext.class).newInstance(app);
                }
                catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            Parent root = loader.load();
            stage.getScene().setRoot(root);
        }
        catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }
}
