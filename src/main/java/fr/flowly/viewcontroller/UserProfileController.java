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
        if (getSessionManager().isTouristConnected()) {
            historyCombo.setItems(FXCollections.observableArrayList(
                getSessionManager()
                    .getTourist()
                    .getHistory()
                    .stream()
                    .filter(id -> getMapManager().getSites().containsKey(id))
                    .map(id -> getMapManager().getSites().get(id).getName())
                    .toList()
                    .reversed()
            ));
        }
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