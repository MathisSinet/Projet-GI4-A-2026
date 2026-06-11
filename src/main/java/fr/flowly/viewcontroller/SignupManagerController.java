package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class SignupManagerController extends BaseController {

    private AppContext localApp;
    
    @FXML private TextField usernameField; 
    @FXML private PasswordField passwordField;

    public SignupManagerController(AppContext app) {
        super(app);
        this.localApp = app; 
    }

    @FXML
    private void handleSignupAction(ActionEvent event) {
    	
    	String securePassword = (passwordField != null && !passwordField.getText().isEmpty())
    							? passwordField.getText()
    							: "Azertyuiop&*95";

        fr.flowly.user.Manager newManager = new fr.flowly.user.Manager(
            1, 
            "MonManager", 
            securePassword, 
            "manager@flowly.fr", 
            null
        );

        this.localApp.setConnectedAccount(newManager);
        switchTo("manager_profile.fxml");
    }
    
    @FXML
    private void handleBackAction(ActionEvent event) {
    	switchTo("register_choice.fxml");
    }
}