package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

public class ManagerReferenceController extends BaseController {
    
    @FXML private ComboBox<String> locationsComboBox;
    @FXML private TextField locationNameField;
    @FXML private TextField latitudeField;
    @FXML private TextField longitudeField;
    
    public ManagerReferenceController(AppContext app) {
        super(app);
    }
    
    @FXML
    public void initialize() {
        // TODO
    	if (locationsComboBox != null) {
	        locationsComboBox.setItems(FXCollections.observableArrayList(
	            "Location 1 (Lat: 35.6762, Lon: 145.1325)",
	            "Location 2 (Lat: 35.1235, Lon: 139.1458)",
	            "Location 3 (Lat: 35.5457, Lon: 145.2087)",
	            "Location 4 (Lat: 35.5258, Lon: 125.5108)"                
	        ));
    	}
	 }
    
    @FXML
    private void handleHomeAction(ActionEvent event) {
        switchTo("map_city.fxml");
    }
    
    @FXML
    private void handleExploreAction(ActionEvent event) {
        switchTo("explore.fxml");
    }
}