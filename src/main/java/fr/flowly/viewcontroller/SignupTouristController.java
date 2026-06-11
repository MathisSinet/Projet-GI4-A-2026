package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class SignupTouristController extends BaseController {
	
    private AppContext localApp;

    @FXML private TextField usernameField;
    @FXML private TextField passwordField;
    

    public SignupTouristController(AppContext app) {
        super(app);
        this.localApp = app;
    }

    
    @FXML
    private void handleSignupAction(ActionEvent event) {
    	
    	
    	String securePassword = (passwordField != null && !passwordField.getText().isEmpty())
    							? passwordField.getText()
    							: "Azertyuiop&*95";
        fr.flowly.user.Tourist newTourist = new fr.flowly.user.Tourist(
            2, 
            "MonTourist", 
            securePassword, 
            "tourist@flowly.fr"
        );

        this.localApp.setConnectedAccount(newTourist);
        switchTo("user_profile.fxml");
    }
    
    
    @FXML
    private void handleBackAction(ActionEvent event) {
    	switchTo("register_choice.fxml");
    }
}