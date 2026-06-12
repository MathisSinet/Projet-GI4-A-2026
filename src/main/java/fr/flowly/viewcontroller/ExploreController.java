package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.ToggleButton;

/**
 * Controller for the exploration and filtering view.
 */
public class ExploreController extends BaseController {

    @FXML private Button homeButton;
    @FXML private ToggleGroup fouleGroup;
    @FXML private ToggleGroup interetGroup;
    @FXML private ToggleGroup prixGroup;
    @FXML private Slider distanceSlider;
    
    private AppContext localApp;

    /**
     * Initializes the controller with the application context.
     * @param app the main application context
     */
    public ExploreController(AppContext app) {
        super(app);
        this.localApp = app;
    }

    /**
     * Handles the click event on the Home button to navigate back to the city map view.
     * @param event the action event triggered by the button click
     */
    @FXML
    private void handleHomeAction(ActionEvent event) {
        // Switch back to the main map screen
        switchTo("map_city.fxml");
    }
    
    @FXML
    private void handleProfileAction(ActionEvent event) {
    	switchTo("user_profil.fxml");
    }
    
    
    @FXML 
    private void handleApplyFiltersAction(ActionEvent event) {
    	
    	ToggleButton selectedFoule = (ToggleButton) fouleGroup.getSelectedToggle();
    	String foulePreference = (selectedFoule != null) ? selectedFoule.getText() : "ANY";
    	
    	
    	ToggleButton selectedInteret = (ToggleButton) interetGroup.getSelectedToggle();
    	String interetPreference = (selectedInteret != null) ? selectedInteret.getText() : "ANY";

    	
    	ToggleButton selectedPrix = (ToggleButton) prixGroup.getSelectedToggle();
    	String prixPreference = (selectedPrix != null) ? selectedPrix.getText() : "ANY";
    	
    	double maxDistance = distanceSlider.getValue();
    	
    	fr.flowly.core.MapManager mapManager = localApp.getMapManager();
    	
    	if (mapManager != null) {
    		for (fr.flowly.geometry.VoronoiSite site : mapManager.getSites().values()) {
    			boolean keepVisible = mapManager.isSiteMatchingFilters(site, foulePreference, interetPreference, prixPreference, maxDistance);
    			
    			site.setVisible(keepVisible);
    		}
    	}
    	
    	switchTo("map_city.fxml");
    	
    }   
    
}