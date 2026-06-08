package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

/**
 * Controller for the exploration and filtering view.
 */
public class ExploreController extends BaseController {

    @FXML private Button homeButton;

    /**
     * Initializes the controller with the application context.
     * @param app the main application context
     */
    public ExploreController(AppContext app) {
        super(app);
    }

    /**
     * Handles the click event on the Home button to navigate back to the city map view.
     * @param event the action event triggered by the button click
     */
    @FXML
    private void handleHomeAction(ActionEvent event) {
        // Switch back to the main map screen using the navigation manager
        if (app != null && app.getNavigationManager() != null) {
            app.getNavigationManager().switchTo("map_city.fxml");
        } else {
            System.err.println("NavigationManager is not initialized in AppContext!");
        }
    }
}