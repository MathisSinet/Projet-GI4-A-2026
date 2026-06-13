package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

/**
 * Controller for the user to choose to be a tourist or manager
 */
public class RegisterChoiceController extends BaseController {

	/**
     * Constructor RegisterChoiceController
     * @param app the application context
     */
	public RegisterChoiceController(AppContext app) {
		super(app);
	}

	/**
     * Handles the choice to be a manager action
     * @param event the action triggered by the user
     */
	@FXML
	private void handleManagerChoice(ActionEvent event) {
		switchTo("signup_manager.fxml");
	}
	
	/**
     * Handles the choice to be a tourist action
     * @param event the action triggered by the user
     */
	@FXML
	private void handleTouristChoice(ActionEvent even) {
		switchTo("signup_tourist.fxml");
	}
	
	/**
     * Handles to back to login action
     * @param event the action triggered by the user
     */
	@FXML
	private void handleBackToLoginAction(ActionEvent event) {
		switchTo("login.fxml");
	}

}
