package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import fr.flowly.user.InvalidPasswordException;
import fr.flowly.user.Manager;
import fr.flowly.user.ManagerType;
import fr.flowly.user.UsernameExistsException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;

/**
 * Controller for the visitor to sign up as a manager
 */
public class SignupManagerController extends BaseController {
    @FXML private TextField usernameField; 
    @FXML private PasswordField passwordField;
    @FXML private TextField emailField;
    @FXML private ComboBox<ManagerType> categoryComboBox;
    
    @FXML private Button signUpManagerButton;
    @FXML private Button backManagerButton;
    
    public void initialize() {
    	categoryComboBox.getItems().addAll(
    			ManagerType.MUNICIPALITY,
    			ManagerType.MERCHANTS,
    			ManagerType.RECREATION,
    			ManagerType.CULTURAL);
    }

    public SignupManagerController(AppContext app) {
        super(app);
    }

    @FXML
    private void handleSignupAction(ActionEvent event) {
        Manager newManager;
        if(usernameField.getText().isBlank() || passwordField.getText().isBlank() || emailField.getText().isBlank()
            || categoryComboBox.getValue() == null) {
        	createAndShowAlert(AlertType.WARNING, "Erreur", "Please fill all fields");
    		return;
        }
        
        try {
            newManager = new Manager(
                getDB().generateNextId(), 
                usernameField.getText(), 
                passwordField.getText(), 
                emailField.getText(), 
                categoryComboBox.getValue()
            );
        }
        catch (InvalidPasswordException e) {
            createAndShowAlert(
                AlertType.WARNING, 
                "Error", 
                "Invalid password", 
                "Please choose a more secure password"
            );
            return;
        };

        try {
            getDB().addManager(newManager);
        }
        catch (UsernameExistsException e) {
            createAndShowAlert(
                AlertType.WARNING, 
                "Error", 
                "Username already exists", 
                "Please choose a different username"
            );
            return;
        }
        getSessionManager().loginUser(newManager);
        switchTo("manager_profile.fxml");
    }
    
    @FXML
    private void handleBackAction(ActionEvent event) {
    	switchTo("register_choice.fxml");
    }
    
    @FXML
    private void handleBackToMapAction(ActionEvent event) {
    	switchTo("map_city.fxml");
    }
}
