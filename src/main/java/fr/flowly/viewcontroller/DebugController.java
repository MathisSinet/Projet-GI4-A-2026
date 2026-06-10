package fr.flowly.viewcontroller;

import java.util.function.UnaryOperator;

import fr.flowly.AppContext;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Alert.AlertType;

public class DebugController extends BaseController {
    @FXML private TextField touristQuantityField;
    @FXML private TextField sitesFilenameField;

    public DebugController(AppContext app) {
        super(app);
    }

    /**
     * Initializes the view
     */
    @FXML
    public void initialize() {
        // Filter that only allows digits
        UnaryOperator<TextFormatter.Change> numFilter = change -> {
            String text = change.getControlNewText();
            return text.matches("\\d*") ? change : null;
        };

        touristQuantityField.setTextFormatter(new TextFormatter<>(numFilter));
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
    public void onReturnToMapClick() {
        switchTo("map_city.fxml");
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
}
