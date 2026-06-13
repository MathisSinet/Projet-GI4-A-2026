package fr.flowly.viewcontroller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import fr.flowly.user.Account;
import fr.flowly.AppContext;
import javafx.event.ActionEvent;

/**
* Controller for login view
*/
public class LoginController extends BaseController {
	/** TextField to enter the user's username */
	@FXML private TextField usernameField;
	/** TextPassword to enter the user's password */
	@FXML private PasswordField passwordField;
	/** Button to login in */
	@FXML private Button loginButton;
	/** Button to go as a visitor */
	@FXML private Button noAccountButton;

	/**
	 * Constructor LoginController 
	 * @param app the application context
	 */
    public LoginController(AppContext app) {
    	super(app);
    }

	/**
	 * Authenticates the user with his password and username entered in the login form 
	 * If one of the fields are empty or blank, a warning message is displayed
	 * If the user enters unvalid password or username, a warning message is displayed and the fields are emptied
	 * If the authentification is successful, the user logs into his account and is moved to the explore page
	 */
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

	/**
	 * Redirects the user to the registration page
	 */
	@FXML
	public void goSignUp() {
		switchTo("register_choice.fxml");
	}

	/**
	 * Redirects the user to the login page
	 * @param event action event triggered by the user
	 */
	@FXML
	private void handleBackToLoginAction(ActionEvent event) {
		switchTo("login.fxml");
	}
}
