package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import fr.flowly.user.InvalidPasswordException;
import fr.flowly.user.Tourist;
import fr.flowly.user.UsernameExistsException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TextField;

public class SignupTouristController extends BaseController {
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private TextField passwordField;
    
    public SignupTouristController(AppContext app) {
        super(app);
    }
    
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
    
    @FXML
    private void handleBackAction(ActionEvent event) {
    	switchTo("register_choice.fxml");
    }
}