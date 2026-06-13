package fr.flowly.viewcontroller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import fr.flowly.user.ManagerType;
import fr.flowly.user.Account;
import fr.flowly.user.InvalidPasswordException;
import fr.flowly.user.Manager;
import fr.flowly.AppContext;
import javafx.event.ActionEvent;

/**
* Controller for login view
*/
public class ManagerProfileController extends BaseController {
	@FXML private TextField activityNameField;
	@FXML private TextField addressField;

	@FXML private TextField oldPasswordField;
	@FXML private TextField newPasswordField;
	@FXML private Button changePasswordButton;
	
	@FXML private TextField newEmailField;
	@FXML private Button changeEmailButton;
	
	@FXML private ComboBox<ManagerType> categoryBox;

	/**
	 * Constructor LoginController 
	 * @param app the application context
	 */
    public ManagerProfileController(AppContext app) {
    	super(app);
    }
    
    public void initialize() {
    	Manager manager = (Manager) getSessionManager().getCurrentUser();
    	activityNameField.setText(manager.getUsername());
    	
    	categoryBox.getItems().addAll(
    			ManagerType.MUNICIPALITY,
    			ManagerType.MERCHANTS,
    			ManagerType.RECREATION,
    			ManagerType.CULTURAL);
    	
    	categoryBox.setValue(manager.getType());
    	
    }

    @FXML
    private void handleChangePassword(ActionEvent event) throws Exception{
    	if(newPasswordField.getText().isBlank()) {
    		return;
    	}
    	try {
    		Manager manager = (Manager) getSessionManager().getCurrentUser();
    		manager.changePwd(oldPasswordField.getText(), newPasswordField.getText());
    		
    		createAndShowAlert(
    	            AlertType.INFORMATION,
    	            "Success",
    	            "Password updated"
    	        );

    	    oldPasswordField.clear();
    	    newPasswordField.clear();
    		
    	}catch(InvalidPasswordException e) {
    		createAndShowAlert(
    	            AlertType.WARNING,
    	            "Error",
    	            "Wrong old password or invalid new password"
    	        );
    	}
    }
    
    @FXML
    private void handleChangeEmail(ActionEvent event) {
    	if(newEmailField.getText().isBlank()) {
    		return;
    	}
    	Manager manager = (Manager) getSessionManager().getCurrentUser();
    	manager.setEmail(newEmailField.getText());
    	createAndShowAlert(
	            AlertType.INFORMATION,
	            "Success",
	            "email updated"
	        );
    }
    
    @FXML
    private void handleEditCategory(ActionEvent event) {
    	Manager manager = (Manager) getSessionManager().getCurrentUser();
    	manager.setType(categoryBox.getValue());
    	createAndShowAlert(
	            AlertType.INFORMATION,
	            "Success",
	            "category updated"
	        );
    }


	@FXML
	private void handleLogoutAction(ActionEvent event) {
		getSessionManager().logoutUser();
		switchTo("login.fxml");
	}
	
	@FXML
	private void handleHomeAction(ActionEvent event) {
		switchTo("map.fxml");
	}
	
	@FXML
	private void handleExploreAction(ActionEvent event) {
		switchTo("explore.fxml");
	}
	
}
