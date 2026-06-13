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

public class ManagerProfileController extends BaseController {
    
    @FXML private ComboBox<String> locationsComboBox;
    @FXML private TextField locationNameField;
    @FXML private TextField latitudeField;
    @FXML private TextField longitudeField;
    @FXML private TextField capacityField;
    @FXML private CheckBox freeCheckBox;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button addButton;
    
    private ObservableList<String> managerLocations;
    private int selectedSiteId = -1;
    
    public ManagerProfileController(AppContext app) {
        super(app);
    }
    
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

    private String formatSiteLabel(VoronoiSite site) {
        return String.format("%d - %s (Lat: %.4f, Lon: %.4f)", site.getId(), site.getName(), site.getY(), site.getX());
    }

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

    @FXML
    private void handleHomeAction(ActionEvent event) {
        switchTo("map_city.fxml");
    }
    
    @FXML
    private void handleExploreAction(ActionEvent event) {
        switchTo("explore.fxml");
    }
}