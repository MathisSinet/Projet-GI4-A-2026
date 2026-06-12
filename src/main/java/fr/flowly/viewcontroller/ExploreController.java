package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import fr.flowly.core.CrowdOption;
import fr.flowly.core.PriceOption;
import fr.flowly.user.ManagerType;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.ToggleButton;

/**
 * Controller for the exploration and filtering view.
 */
public class ExploreController extends BaseController {

    @FXML private Button homeButton;
    @FXML private ToggleGroup crowdGroup;
    @FXML private ToggleGroup siteTypeGroup;
    @FXML private ToggleGroup priceGroup;

    /**
     * Initializes the controller with the application context.
     * @param app the main application context
     */
    public ExploreController(AppContext app) {
        super(app);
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
    	switchTo("user_profile.fxml");
    }
    
    
    @FXML 
    private void handleApplyFiltersAction(ActionEvent event) {
    	
    	ToggleButton selectedCrownOption = (ToggleButton) crowdGroup.getSelectedToggle();
        CrowdOption crowdPreference = selectedCrownOption == null ? CrowdOption.ANY : CrowdOption.valueOf(selectedCrownOption.getText());
    	
    	ToggleButton selectedSiteType = (ToggleButton) siteTypeGroup.getSelectedToggle();
    	ManagerType siteTypePreference = selectedSiteType == null ? ManagerType.ANY : ManagerType.valueOf(selectedSiteType.getText());

    	
    	ToggleButton selectedPrice = (ToggleButton) priceGroup.getSelectedToggle();
    	PriceOption pricePreference = selectedPrice == null ? PriceOption.ANY : PriceOption.valueOf(selectedPrice.getText());
    	
    	getMapManager().setFilters(crowdPreference, siteTypePreference, pricePreference);
    	
    	switchTo("map_city.fxml");
    	
    }
    
    @FXML
    private void handleResetFiltersAction(ActionEvent event) {
        crowdGroup.selectToggle(null);
        siteTypeGroup.selectToggle(null);
        priceGroup.selectToggle(null);
        getMapManager().resetFilters();
        switchTo("map_city.fxml");
    }
}