package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import fr.flowly.core.MapManager;
import fr.flowly.user.SessionManager;
import fr.flowly.user.UserDatabase;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

/**
 * Base JavaFX controller
 */
public abstract class BaseController {
    /** Context of the application */
    private final AppContext app;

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
    public UserDatabase getDB() {
        return app.getDB();
    }

    /**
     * Returns the map manager
     * @return the map manager
     */
    public MapManager getMapManager() {
        return app.getMapManager();
    }

    /**
     * Returns the session manager
     * @return the session manager
     */
    public SessionManager getSessionManager() {
        return app.getSessionManager();
    }

    /**
     * Switches the view
     * @param pageName ressource name of the new view
     */
    protected void switchTo(String pageName) {
        app.getNavigationManager().switchTo(pageName);
    }

    /**
     * Returns the pending history search query for centering the map.
     * @return the pending map search query
     */
    public String getCenterMapSearchQuery() {
        return app.getCenterMapSearchQuery();
    }

    /**
     * Stores a pending history search query for centering the map.
     * @param centerMapSearchQuery the query to center on
     */
    public void setCenterMapSearchQuery(String centerMapSearchQuery) {
        app.setCenterMapSearchQuery(centerMapSearchQuery);
    }

    /**
     * Creates and shows an alert
     * @param type alert type
     * @param title alert title
     * @param headerText alert header text
     * @param contentText alert content text
     */
    protected void createAndShowAlert(AlertType type, String title, String headerText, String contentText) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(headerText);
        alert.setContentText(contentText);
        alert.showAndWait();
    }

    /**
     * Creates and shows an alert
     * @param type alert type
     * @param title alert title
     * @param headerText alert header text
     */
    protected void createAndShowAlert(AlertType type, String title, String headerText) {
        createAndShowAlert(type, title, headerText, "");
    }

    /**
     * Handles the profile action
     * It switches to the corresponding page based on the user
     * If the user is a manager, the manager profile is loaded
     * If the user is an admin, the debug mode is loaded
     * If the user is not connected, the login page is loaded
     * else they are switched to the user profile page
     */
    @FXML
    private void handleProfileAction() {
        if (!getSessionManager().isUserConnected()) {
            switchTo("login.fxml"); 
        } else if (getSessionManager().isAdminConnected()) {
            switchTo("debug.fxml");
        } else if (getSessionManager().isManagerConnected()) {
            switchTo("manager_profile.fxml");
        } else {
            switchTo("user_profile.fxml");
        }
    }
    
    /**
     * Redirects the application view back to the main city map screen.
     * @param event the action event captured by the top home button interaction
     */
    @FXML
    private void handleBackToMapAction(ActionEvent event) {
        switchTo("map_city.fxml");
    }

    /**
     * Redirects the application view back to the explore screen.
     * @param event the action event captured by the top home button interaction
     */
    @FXML
    private void handleExploreAction(ActionEvent event) {
        switchTo("explore.fxml");
    }
    
    /**
     * Handles the user logout interaction by clearing the active session state
     * and redirecting the application window back to the authentication screen.
     * @param event the structural action event caught by the UI button click
     */
    @FXML
    private void handleLogoutAction(ActionEvent event) {
        // 1. Terminate the active account connection from the static memory state
        SessionManager.getInstance().logoutUser();
        
        // 2. Redirect the primary scene rendering back to your login page using the inherited method
        switchTo("login.fxml");
    }
}
