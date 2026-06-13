package fr.flowly.viewcontroller;

import fr.flowly.AppContext;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

/**
 * Controller for the tourist profile page
 */
public class UserProfileController extends BaseController {
    /** Label that displays the tourist's username */
    @FXML private Label usernameLabel;
    /** ComboBox that displays the tourist's most recent locations sites visited */
    @FXML private ComboBox<String> historyCombo;

    /**
     * Constructor for UserProfileController
     * @param app the application context
     */
    public UserProfileController(AppContext app) {
        super(app);
    }

    /**
     * Initialize the tourist profile page.
     * If the tourist is connected : username and recent locations visited are shown.
     */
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

    /**
     * Displays the tourist's selected location in his history.
     * if there's no location selected nothing happens, if not the location is centered on the map and the user switches to the map page.
     * @param event the action triggered by the user
     */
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
