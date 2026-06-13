package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import fr.flowly.core.CrowdOption;
import fr.flowly.core.PriceOption;
import fr.flowly.user.ManagerType;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.ToggleButton;

/**
 * Controller for the exploration and filtering view.
 */
public class ExploreController extends BaseController {

    /** ToggleGroup to select crowd preference */
    @FXML private ToggleGroup crowdGroup;
    /** ToggleGroup to select type of site preference */
    @FXML private ToggleGroup siteTypeGroup;
    /** ToggleGroup to select price preference */
    @FXML private ToggleGroup priceGroup;

    /**
     * Initializes the controller with the application context.
     * @param app the main application context
     */
    public ExploreController(AppContext app) {
        super(app);
    }

    /**
     * Handles the filters and applies them on the map
     * If there is no toggle selected, no modification are applied
     * else the ones that are selected and modified while be applied to the map.
     * The user is switch up to the map page.
     * @param event the action is triggered by the user
     */
    @FXML 
    private void handleApplyFiltersAction(ActionEvent event) {
    	
    	ToggleButton selectedCrownOption = (ToggleButton) crowdGroup.getSelectedToggle();
        CrowdOption crowdPreference = selectedCrownOption == null ? CrowdOption.ANY : CrowdOption.valueOf(selectedCrownOption.getText());
    	
    	ToggleButton selectedSiteType = (ToggleButton) siteTypeGroup.getSelectedToggle();
    	ManagerType siteTypePreference = selectedSiteType == null ? ManagerType.ANY : ManagerType.valueOf(selectedSiteType.getText());

    	
    	ToggleButton selectedPrice = (ToggleButton) priceGroup.getSelectedToggle();
    	PriceOption pricePreference = selectedPrice == null ? PriceOption.ANY : PriceOption.valueOf(selectedPrice.getText());
    	
    	getMapManager().setFilters(crowdPreference, siteTypePreference, pricePreference, getDB());
    	
    	switchTo("map_city.fxml");
    	
    }

     /**
     * Handles the reset of the filters action
     * @param event the action is triggered by the user
     */
    @FXML
    private void handleResetFiltersAction(ActionEvent event) {
        crowdGroup.selectToggle(null);
        siteTypeGroup.selectToggle(null);
        priceGroup.selectToggle(null);
        getMapManager().resetFilters();
        switchTo("map_city.fxml");
    }
}
