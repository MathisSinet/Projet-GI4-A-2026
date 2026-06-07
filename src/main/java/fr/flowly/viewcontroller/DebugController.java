package fr.flowly.viewcontroller;

import java.util.function.UnaryOperator;

import fr.flowly.AppContext;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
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

            Alert alert = new Alert(AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Sites imported successfully");
            alert.showAndWait();
        }
        catch (java.io.IOException e) {
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Warning");
            alert.setHeaderText("Could not import sites");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}
