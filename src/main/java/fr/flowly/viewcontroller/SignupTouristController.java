package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import fr.flowly.user.InvalidPasswordException;
import fr.flowly.user.Tourist;
import fr.flowly.user.UsernameExistsException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TextField;

/**
 * Controller for the visitor to sign up as a tourist
 */
public class SignupTouristController extends BaseController {
    /** TextField to enter the user's username */
    @FXML private TextField usernameField;
    /** TextField to enter the user's email */
    @FXML private TextField emailField;
    /** TextField to enter the user's password */
    @FXML private TextField passwordField;

    /**
     * Constructor for SignupTouristController
     * @param app the application context
     */
    public SignupTouristController(AppContext app) {
        super(app);
    }

    /**
     * Handles the sign up by verifying that :
     * every field is filled, if not nothing happens
     * if the password is not valid, an error message is shown and the user needs to try again
     * if a username is already taken, an error message is shown and the user needs to try again
     * else the user is signed up and is switched to his user profile
     * @param event the action triggered by the user
     */
    @FXML
    private void handleSignupAction(ActionEvent event) {
    	Tourist newTourist;

        if (usernameField.getText().isBlank() 
            || passwordField.getText().isBlank() 
            || emailField.getText().isBlank()
        ) {
            return;
        }

        try {
            newTourist = new Tourist(
                getDB().generateNextId(), 
                usernameField.getText(), 
                passwordField.getText(), 
                emailField.getText()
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
            getDB().addTourist(newTourist);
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
        getSessionManager().loginUser(newTourist);
        getMapManager().addTourist(newTourist);
        switchTo("user_profile.fxml");
    }

    /**
     * Handles the go backButton to switch to the register choice page
     * @param event the action triggered by the user
     */
    @FXML
    private void handleBackAction(ActionEvent event) {
    	switchTo("register_choice.fxml");
    }
}
