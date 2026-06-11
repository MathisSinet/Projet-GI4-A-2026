package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import fr.flowly.user.InvalidPasswordException;
import fr.flowly.user.Manager;
import fr.flowly.user.UsernameExistsException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;

public class SignupManagerController extends BaseController {
    @FXML private TextField usernameField; 
    @FXML private PasswordField passwordField;

    public SignupManagerController(AppContext app) {
        super(app);
    }

    @FXML
    private void handleSignupAction(ActionEvent event) {
        Manager newManager;
        try {
            newManager = new Manager(
                getDB().generateNextId(), 
                usernameField.getText(), 
                passwordField.getText(), 
                "manager@flowly.fr", 
                null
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
}