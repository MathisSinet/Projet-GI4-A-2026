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
    
    private AppContext localApp;

    /**
     * Initializes the controller with the application context.
     * @param app the main application context
     */
    public ExploreController(AppContext app) {
        super(app);
        this.localApp = app;
    }

    /**
     * Handles the click event on the Home button to navigate back to the city map view.
     * @param event the action event triggered by the button click
     */
    @FXML
    private void handleHomeAction(ActionEvent event) {
        // Switch back to the main map screen
        switchTo("map_city.fxml");
    }
    
    @FXML
    private void handleProfilAction() {
        System.out.println("[Explore -> Profil] Clic détecté.");
        
        fr.flowly.user.Account currentUser = this.localApp.getConnectedAccount();
        
        if (currentUser == null) {
            System.out.println("Vous n'êtes pas connecté. Redirection choix inscription.");
            switchTo("register_choice.fxml"); 
        } else if (currentUser instanceof fr.flowly.user.Manager) {
            switchTo("manager_profile.fxml");
        } else {
            switchTo("user_profile.fxml");
        }
    }
}