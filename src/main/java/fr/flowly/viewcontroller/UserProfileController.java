package fr.flowly.viewcontroller;

import fr.flowly.AppContext;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

public class UserProfileController extends BaseController {
    @FXML private Label usernameLabel;
    @FXML private ComboBox<String> historyCombo;

    public UserProfileController(AppContext app) {
        super(app);
    }

    @FXML
    public void initialize() {
        if (getSessionManager().isTouristConnected()) {
            usernameLabel.setText(getSessionManager().getTourist().getUsername());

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
    private void handleShowHistoryOnMap(ActionEvent event) {
        String selectedLocation = historyCombo.getValue();
        if (selectedLocation == null || selectedLocation.isBlank()) {
            return;
        }

        getMapManager().resetFilters();
        setCenterMapSearchQuery(selectedLocation);
        switchTo("map_city.fxml");
    }
}