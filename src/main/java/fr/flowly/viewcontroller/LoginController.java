package fr.flowly.viewcontroller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import fr.flowly.user.Account;
import fr.flowly.AppContext;
import javafx.event.ActionEvent;

public class LoginController extends BaseController {
	@FXML private TextField usernameField;
	@FXML private PasswordField passwordField;
	@FXML private Button loginButton;
	@FXML private Button noAccountButton;

    public LoginController(AppContext app) {
    	super(app);
    }
    
    @FXML
    public void login() {
    	if(usernameField.getText().isBlank() || passwordField.getText().isBlank()) {
    		createAndShowAlert(AlertType.WARNING, "Erreur", "Please fill both fields");
    		return;
    	}
    	
    	Account account = getDB().authenticate(usernameField.getText(), passwordField.getText());
    	
    	if(account != null) {
    		getSessionManager().loginUser(account);
    		switchTo("explore.fxml");
    	} else {
    		passwordField.clear();
    		usernameField.clear();
			createAndShowAlert(AlertType.WARNING, "Erreur", "Invalid username or password");
    		return;
    	}
    }

	@FXML
	public void goSignUp() {
		switchTo("register-choice.fxml");
	}
	
	@FXML
	private void handleBackToLoginAction(ActionEvent event) {
		switchTo("login.fxml");
	}
}