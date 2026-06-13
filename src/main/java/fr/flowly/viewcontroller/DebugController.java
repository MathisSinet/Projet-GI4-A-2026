package fr.flowly.viewcontroller;

import java.util.function.UnaryOperator;

import fr.flowly.AppContext;
import javafx.fxml.FXML;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.MouseEvent;

public class DebugController extends BaseController {
    private static final int SLIDER_MAX = 10000;

    @FXML private TextField touristQuantityField;
    @FXML private TextField sitesFilenameField;
    @FXML private Slider touristCountSlider;

    public DebugController(AppContext app) {
        super(app);
    }

    /**
     * Initializes the view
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

    @FXML
    public void onTouristCountSliderReleased(MouseEvent event) {
        getMapManager().setRandomTouristCount((int) Math.round(touristCountSlider.getValue()));
    }
}
