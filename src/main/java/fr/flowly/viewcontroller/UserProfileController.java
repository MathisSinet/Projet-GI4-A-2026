package fr.flowly.viewcontroller;

import fr.flowly.AppContext;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import fr.flowly.user.SessionManager;
import javafx.event.ActionEvent;

public class UserProfileController extends BaseController {
    @FXML private ComboBox<String> historyCombo;
    @FXML private ComboBox<String> favorisCombo;

    public UserProfileController(AppContext app) {
        super(app);
    }

    @FXML
    public void initialize() {        
        historyCombo.setItems(FXCollections.observableArrayList(
            "Place 1 ", 
            "Place 2 ", 
            "Place 3 ", 
            "Place 4 "
        ));

        favorisCombo.setItems(FXCollections.observableArrayList(
            "Place 1 ", 
            "Place 3 "
        ));
    }
    
}