package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class RegisterChoiceController extends BaseController {
	
	public RegisterChoiceController(AppContext app) {
		super(app);
	}
	
	@FXML
	private void handleManagerChoice(ActionEvent event) {
		switchTo("signup_manager.fxml");
	}
	
	
	@FXML
	private void handleTouristChoice(ActionEvent even) {
		switchTo("signup_tourist.fxml");
	}
	
	
	@FXML
	private void handleBackToLoginAction(ActionEvent event) {
		switchTo("Onboarding.fxml");
	}

}
