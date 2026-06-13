package fr.flowly.viewcontroller;

import java.util.function.UnaryOperator;

import fr.flowly.AppContext;
import javafx.fxml.FXML;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.MouseEvent;

/**
 * Controller for the debug mode for development and testing features
 */
public class DebugController extends BaseController {
    /** static max number applied to the slider */
    private static final int SLIDER_MAX = 10000;

    /** TextField for the quantity of tourist in a location */
    @FXML private TextField touristQuantityField;
    /** TextField for the name of the location */
    @FXML private TextField sitesFilenameField;
    /** Slider to adjust the number of generated tourists */
    @FXML private Slider touristCountSlider;

    /**
     * Constructor for DebugController
     * @param app the application context
     */
    public DebugController(AppContext app) {
        super(app);
    }

    /**
     * Initializes the view
     * It reset the filters and slider visibility and value based on current simulation state
     * If the number of random tourist count is superior to the max of the slider, the slider is not visible
     * else slider updates with the random number and is now visible
     */
    @FXML
    public void initialize() {
        getMapManager().resetFilters();
        // Filter that only allows digits
        UnaryOperator<TextFormatter.Change> numFilter = change -> {
            String text = change.getControlNewText();
            return text.matches("\\d*") ? change : null;
        };

        touristQuantityField.setTextFormatter(new TextFormatter<>(numFilter));

        touristCountSlider.setMax(SLIDER_MAX);
        if (getMapManager().getRandomTouristCount() > SLIDER_MAX) {
            touristCountSlider.setVisible(false);
        }
        else {
            touristCountSlider.setValue(getMapManager().getRandomTouristCount());
            touristCountSlider.setVisible(true);
        }
    }

    /**
     * Adds a number of randomly generated tourists based on user input.
     * If there's any invalid input or empty fields, they will be safely ignored.
     */
    @FXML
    public void onAddTourists() {
        try {
            int numTourists = Integer.parseInt(touristQuantityField.getText());
            if (numTourists > 0) {
                getMapManager().addRandomTourists(numTourists);
            }
        }
        catch (NumberFormatException e) {

        }
    }

    /**
     * Imports site data from a file specified by the user.
     * Displays an warning message if the file name is not found and the success message if it did
     */
    @FXML
    public void onImportSites() {
        try {
            String fileName = sitesFilenameField.getText();
            getMapManager().bulkImportSites(fileName);
            createAndShowAlert(AlertType.INFORMATION, "Success", "Sites imported successfully");
        }
        catch (java.io.IOException e) {
            createAndShowAlert(AlertType.WARNING, "Warning", "Could not import sites", e.getMessage());
        }
    }

    /**
     * Updates the random tourist generation count when the slider is released.
     * @param event the action triggered by the mouse action
     */
    @FXML
    public void onTouristCountSliderReleased(MouseEvent event) {
        getMapManager().setRandomTouristCount((int) Math.round(touristCountSlider.getValue()));
    }
}
