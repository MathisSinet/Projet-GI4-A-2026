package fr.flowly.viewcontroller;

import fr.flowly.AppContext;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;

public class UserProfileController extends BaseController {
    @FXML private ComboBox<String> historyCombo;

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
    }
    
    @FXML
    private void handleExploreAction(ActionEvent event) {
        switchTo("explore.fxml");
    }
    
    @FXML 
    private void handleHomeAction(ActionEvent event) {
    	switchTo("map_city.fxml");
    }
}