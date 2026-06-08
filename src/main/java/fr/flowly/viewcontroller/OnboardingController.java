package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

/**
 * Controller for the onboarding/welcome view.
 */
public class OnboardingController extends BaseController {

    /**
     * Initializes the onboarding controller.
     * @param app the main application context
     */
    public OnboardingController(AppContext app) {
        super(app);
    }

    /**
     * Handles the click event on the DISCOVER button to navigate to the city map view.
     * @param event the action event triggered by the button click
     */
    @FXML
    private void onViewButtonClick(ActionEvent event) {
        switchTo("map_city.fxml");
    }
}