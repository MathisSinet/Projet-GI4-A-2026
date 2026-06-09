package fr.flowly.viewcontroller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import fr.flowly.user.Account;
import fr.flowly.user.SessionManager;
import fr.flowly.AppContext;

public class LoginController {
   
	@FXML
	private TextField usernameField;
	@FXML
	private PasswordField passwordField;
	
	@FXML
	private Button loginButton;
	@FXML
	private Button noAccountButton;
	
	private SessionManager sm;
	private AppContext ap;


    public LoginController() {
    	this.sm = SessionManager.getInstance();
    }

    public void setApp(AppContext ap) {
        this.ap = ap;
    }
    
    @FXML
    public void login() {
    	
    	if(usernameField.getText().isBlank() || passwordField.getText().isBlank()) {
    		System.out.println("remplir les champs");
    		return;
    	}
    	
    	Account account = ap.getDB().authenticate(usernameField.getText(), passwordField.getText());
    	
    	if(account != null) {
    		sm.loginUser(account);
    		ap.getNavigationManager().switchTo("explore.fxml");
    	}else {
    		System.out.println("nom utilisateur ou mot de passe incorrecte");
    		passwordField.clear();
    		usernameField.clear();
    		return;
    	}
    }
    
    @FXML
    public void logout() {
    	if(sm.isUserConnected()) {
    		sm.logoutUser();
        	ap.getNavigationManager().switchTo("register-choice.fxml");
    	}
    }
    
    @FXML
    public void goAsVisitor() {
    	sm.logoutUser();
    	ap.getNavigationManager().switchTo("explore.fxml");
    }
    
   
}