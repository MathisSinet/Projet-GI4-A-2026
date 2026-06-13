package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import fr.flowly.geometry.VoronoiSite;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;

/**
 * Controller for the manager profile view.
 * <p>
 * This controller allows a connected manager to view and edit their managed
 * locations, including location details, capacity, coordinates, and whether
 * the location is free. It also supports adding, updating, deleting locations,
 * and navigating back to the map or explore views.
 */
public class ManagerProfileController extends BaseController {
    
    /** ComboBox of the locations owned by the manager. */
    @FXML private ComboBox<String> locationsComboBox;
    
    /** Field for the name of the location */
    @FXML private TextField locationNameField;
    /** Field for the latitude of the location */
    @FXML private TextField latitudeField;
    /** Field for the longitude of the location */
    @FXML private TextField longitudeField;
    /** Field for the capacity of the location */
    @FXML private TextField capacityField;
    /** Field for the checkbox to tell if the location is free to visit */
    @FXML private CheckBox freeCheckBox;
    /** Button to update the location */
    @FXML private Button updateButton;
    /** Button to delete the location */
    @FXML private Button deleteButton;
    /** Button to add a new location */
    @FXML private Button addButton;
    
    /** List to tell the content of the location ComboBox */
    private ObservableList<String> managerLocations;
    /** Id of the current selected site */
    private int selectedSiteId = -1;
    
    /**
     * Constructor for ManagerProfileController
     * @param app app context
     */
    public ManagerProfileController(AppContext app) {
        super(app);
    }
    
    /**
     * Initializes the manager profile view.
     * <p>
     * Sets up the manager location list, resets filters, and binds the selection
     * change handler for the location ComboBox.
     */
    @FXML
    public void initialize() {
        getMapManager().resetFilters();
        managerLocations = FXCollections.observableArrayList();
        if (locationsComboBox != null) {
            locationsComboBox.setItems(managerLocations);
            locationsComboBox.setOnAction(event -> onLocationSelected());
        }
        refreshLocationList();
    }

    /**
     * Refreshes the location list shown to the manager and clears the detail form.
     */
    private void refreshLocationList() {
        managerLocations.clear();
        selectedSiteId = -1;
        if (locationNameField != null) locationNameField.clear();
        if (latitudeField != null) latitudeField.clear();
        if (longitudeField != null) longitudeField.clear();
        if (capacityField != null) capacityField.clear();
        if (freeCheckBox != null) freeCheckBox.setSelected(false);

        if (!getSessionManager().isManagerConnected()) {
            return;
        }

        int managerId = getSessionManager().getManager().getId();
        getMapManager().getSites().values().stream()
            .filter(site -> site.getManagerId() == managerId)
            .sorted((a, b) -> Integer.compare(a.getId(), b.getId()))
            .map(this::formatSiteLabel)
            .forEach(managerLocations::add);
    }

    /**
     * Formats the site label
     * @param site site to format
     * @return formatted string for the site label
     */
    private String formatSiteLabel(VoronoiSite site) {
        return String.format("%d - %s (Lat: %.4f, Lon: %.4f)", site.getId(), site.getName(), site.getY(), site.getX());
    }

    /**
     * Loads the selected location details into the edit form when a manager
     * selects a site from the ComboBox.
     */
    private void onLocationSelected() {
        String value = locationsComboBox.getValue();
        if (value == null || value.isBlank()) {
            return;
        }
        try {
            int id = Integer.parseInt(value.split(" ")[0]);
            VoronoiSite site = getMapManager().getSites().get(id);
            if (site == null) {
                return;
            }
            selectedSiteId = id;
            locationNameField.setText(site.getName());
            latitudeField.setText(String.valueOf(site.getY()));
            longitudeField.setText(String.valueOf(site.getX()));
            capacityField.setText(String.valueOf(site.getMaxCapacity()));
            freeCheckBox.setSelected(site.isSiteFree());
        } catch (Exception ignored) {
            // ignore invalid selection label
        }
    }

    /**
     * Handles the Update button action and applies changes to the currently
     * selected manager location.
     *
     * @param event the action event triggered by the update button
     */
    @FXML
    private void handleUpdateAction(ActionEvent event) {
        if (selectedSiteId < 0) {
            createAndShowAlert(javafx.scene.control.Alert.AlertType.WARNING, "No site selected", "Please select a location first.");
            return;
        }
        try {
            String name = locationNameField.getText().trim();
            double lat = Double.parseDouble(latitudeField.getText().trim());
            double lon = Double.parseDouble(longitudeField.getText().trim());
            int capacity = Integer.parseInt(capacityField.getText().trim());
            boolean isFree = freeCheckBox.isSelected();

            VoronoiSite site = getMapManager().getSites().get(selectedSiteId);
            if (site == null) {
                createAndShowAlert(AlertType.ERROR, "Site not found", "Unable to update the selected location.");
                return;
            }
            site.setName(name);
            site.setMaxCapacity(capacity);
            site.setFree(isFree);
            getMapManager().moveSite(selectedSiteId, lon, lat);
            refreshLocationList();
            createAndShowAlert(AlertType.INFORMATION, "Location updated", "Your location has been updated successfully.");
        } catch (NumberFormatException e) {
            createAndShowAlert(AlertType.ERROR, "Invalid input", "Please verify latitude, longitude and capacity values.");
        }
    }

    /**
     * Handles the Delete button action and removes the selected location.
     *
     * @param event the action event triggered by the delete button
     */
    @FXML
    private void handleDeleteAction(ActionEvent event) {
        if (selectedSiteId < 0) {
            createAndShowAlert(javafx.scene.control.Alert.AlertType.WARNING, "No site selected", "Please select a location to delete.");
            return;
        }
        getMapManager().removeSite(selectedSiteId);
        selectedSiteId = -1;
        refreshLocationList();
        createAndShowAlert(javafx.scene.control.Alert.AlertType.INFORMATION, "Location deleted", "The selected location has been removed.");
    }

    /**
     * Handles the Add New button action and creates a new manager location.
     *
     * @param event the action event triggered by the add button
     */
    @FXML
    private void handleAddAction(ActionEvent event) {
        try {
            String name = locationNameField.getText().trim();
            double lat = Double.parseDouble(latitudeField.getText().trim());
            double lon = Double.parseDouble(longitudeField.getText().trim());
            int capacity = Integer.parseInt(capacityField.getText().trim());
            boolean isFree = freeCheckBox.isSelected();
            if (name.isEmpty()) {
                createAndShowAlert(AlertType.WARNING, "Missing name", "Please enter a name for the new location.");
                return;
            }
            int newId = getMapManager().getSites().keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
            int managerId = getSessionManager().getManager().getId();
            VoronoiSite newSite = new VoronoiSite(newId, name, lon, lat, capacity, managerId, isFree);
            if (!getMapManager().inBounds(newSite)) {
                createAndShowAlert(AlertType.ERROR, "Invalid input", "Coordinates are out of range.");
                return;
            }
            getMapManager().addSite(newSite);
            refreshLocationList();
            createAndShowAlert(AlertType.INFORMATION, "Location added", "A new location has been added to your collection.");
        } catch (NumberFormatException e) {
            createAndShowAlert(AlertType.ERROR, "Invalid input", "Please verify latitude, longitude and capacity values.");
        }
    }
}