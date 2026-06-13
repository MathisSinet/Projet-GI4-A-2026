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
    /** TextField to enter the user's username */
    @FXML private TextField usernameField; 
    /** TextPassword to enter the user's password */
    @FXML private PasswordField passwordField;
    /** TextField to enter the user's email */
    @FXML private TextField emailField;
    /** ComboBox with list of ManagerType to select a category of business */
    @FXML private ComboBox<ManagerType> categoryComboBox;

    /** Button to sign up */
    @FXML private Button signUpManagerButton;
    /** Button to go back */
    @FXML private Button backManagerButton;

    /**
     * Initialize the ComboBox to showcase the category options for a manager to choose from
     */
    public void initialize() {
    	categoryComboBox.getItems().addAll(
    			ManagerType.MUNICIPALITY,
    			ManagerType.MERCHANTS,
    			ManagerType.RECREATION,
    			ManagerType.CULTURAL);
    }

    /**
     * Constructor for SignupManagerController
     * @param app the application context
     */
    public SignupManagerController(AppContext app) {
        super(app);
    }

     /**
     * Handles the sign up for the user.
     * if one of the fields is empty, an error message is shown.
     * if the username is taken or the password is not valid, an error message is shown for each occassion
     * else the user is signed up as a manager and is switched to his manager profile
     * @param app the application context
     */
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
    
    /**
     * Handles the go back action
     * @param event the action triggered by the user
     */
    @FXML
    private void handleBackAction(ActionEvent event) {
    	switchTo("register_choice.fxml");
    }

    /**
     * Handles the go back to the map action
     * @param event the action triggered by the user
     */
    @FXML
    private void handleBackToMapAction(ActionEvent event) {
    	switchTo("map_city.fxml");
    }
}
