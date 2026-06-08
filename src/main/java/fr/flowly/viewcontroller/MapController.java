package fr.flowly.viewcontroller;

import fr.flowly.AppContext;


import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.event.ActionEvent;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.control.TextField;

import com.gluonhq.maps.MapView;
import com.gluonhq.maps.MapPoint;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class MapController extends BaseController {
    @FXML private StackPane mapRootPane; 

    @FXML private StackPane hoverPopupOverlay;
    @FXML private Label popupNameLabel;
    @FXML private Label popupTypeLabel;
    @FXML private Label popupCapacityLabel;
    @FXML private Label popupTouristsLabel;
    
    @FXML private Button explorerButton;
    @FXML private TextField searchField;
    
    private MapView mapView;

    public MapController(AppContext app) {
        super(app);
    }

    @FXML
    public void initialize() {
        this.mapView = new MapView();

        // 1. Center the map on Kyoto
        MapPoint kyotoCenter = new MapPoint(35.0116, 135.7681);
        mapView.setCenter(kyotoCenter);
        mapView.setZoom(14);
        

        // 2. Create layers
        BubbleLayer bubbleLayer = new BubbleLayer(this);
        VoronoiLayer voronoiLayer = new VoronoiLayer();
        TouristLayer touristLayer = new TouristLayer();
        DelaunayLayer delaunayLayer = new DelaunayLayer();
        delaunayLayer.setVisible(false);

        // 3. Load items
        bubbleLayer.loadItems(getMapManager());
        voronoiLayer.loadItems(getMapManager());
        touristLayer.loadItems(getMapManager());
        delaunayLayer.loadItems(getMapManager());

        // 4. Add layers
        mapView.addLayer(bubbleLayer);
        mapView.addLayer(voronoiLayer);
        mapView.addLayer(delaunayLayer);
        mapView.addLayer(touristLayer);

        // 5. Toggle controls
        VBox togglePanel = new VBox(10);
        togglePanel.setAlignment(Pos.CENTER_RIGHT);
        togglePanel.setPadding(new Insets(12));
        togglePanel.setPickOnBounds(false);

        Button delaunayToggle = new Button();
        delaunayToggle.setPrefSize(40, 40);
        delaunayToggle.setMinSize(40, 40);
        delaunayToggle.setMaxSize(40, 40);
        delaunayToggle.setStyle(
                "-fx-background-color: white; " +
                "-fx-background-radius: 10; " +
                "-fx-border-color: #d1d5db; " +
                "-fx-border-radius: 10; " +
                "-fx-cursor: hand;"
        );

        Polygon triangleIcon = new Polygon(0, 14, 14, 14, 7, 4);
        triangleIcon.setStroke(Color.BLACK);
        triangleIcon.setFill(Color.TRANSPARENT);
        triangleIcon.setStrokeWidth(1);
        triangleIcon.setScaleX(1.4);
        triangleIcon.setScaleY(1.4);
        delaunayToggle.setGraphic(triangleIcon);
        delaunayToggle.setOnAction(event -> {
            boolean visible = !delaunayLayer.isVisible();
            delaunayLayer.setVisible(visible);
            if (visible) {
                delaunayToggle.setStyle(
                        "-fx-background-color: #5ce1e6; " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: #5ce1e6; " +
                        "-fx-border-radius: 10; " +
                        "-fx-cursor: hand;"
                );
            } else {
                delaunayToggle.setStyle(
                        "-fx-background-color: white; " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: #d1d5db; " +
                        "-fx-border-radius: 10; " +
                        "-fx-cursor: hand;"
                );
            }
        });

        togglePanel.getChildren().add(delaunayToggle);
        StackPane.setAlignment(togglePanel, Pos.TOP_RIGHT);
        StackPane.setMargin(togglePanel, new Insets(12));

        // 6. Show map and controls
        mapRootPane.getChildren().addAll(mapView, togglePanel);
    }

    
    public void updateAndShowPopup(String name, String type, String capacity, String tourists, String distance) {
        popupNameLabel.setText(name);
        popupTypeLabel.setText(type);
        popupCapacityLabel.setText(capacity);
        popupTouristsLabel.setText(tourists);
        popupNameLabel.setText(distance);
        
        hoverPopupOverlay.setVisible(true);
    }

    
    public void hidePopup() {
        hoverPopupOverlay.setVisible(false);
    }
    
    /**
     * Handles the click event on the Explorer button to navigate to the exploration view.
     * * @param event the action event triggered by the button click
     */
    @FXML
    private void handleExploreAction(ActionEvent event) {
        // 1. Retrieve the navigation manager instance from the AppContext
        if (app != null && app.getNavigationManager() != null) {
            
            // 2. Request the navigation manager to switch to the explore view
            app.getNavigationManager().switchTo("explore.fxml");
            
        } else {
            System.err.println("NavigationManager is not initialized in AppContext!");
        }
    }
    
    /**
     * Handles the search action by scanning the defaultsites.csv file inside the root data folder.
     * @param event the action event triggered
     */
    @FXML
    private void handleSearchAction(ActionEvent event) {
        String query = searchField.getText().trim().toLowerCase();

        if (query.isEmpty()) {
            return;
        }

        String cvsSplitBy = ","; 
        boolean found = false;
        double targetLat = -1;
        double targetLon = -1;
        String matchName = "";

        // Path pointing directly to the root project data directory
        String csvPath = "data/defaultsites.csv";

        try (java.io.FileReader fr = new java.io.FileReader(csvPath);
             BufferedReader br = new BufferedReader(fr)) {
            
            br.readLine(); // Skip header line (id,longitude,latitude,name...)

            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue; // Skip empty lines

                // Clean the line by removing matching quotes from the CSV structure
                line = line.replace("\"", "");
                String[] locationData = line.split(cvsSplitBy);
                
                // Ensure the line contains enough columns to prevent index out of bounds
                if (locationData.length > 3) {
                    // Index 3 corresponds to the site name
                    String placeName = locationData[3].trim().toLowerCase();

                    if (placeName.contains(query)) {
                        try {
                            // Index 1 is Longitude, Index 2 is Latitude
                            targetLon = Double.parseDouble(locationData[1].trim());
                            targetLat = Double.parseDouble(locationData[2].trim());
                            matchName = locationData[3].trim();
                            found = true;
                            break; 
                        } catch (NumberFormatException nfe) {
                            System.err.println("Skipping bad coordinates on line: " + line);
                        }
                    }
                }
            }

        } catch (java.io.FileNotFoundException e) {
            System.err.println("Error: File not found at path: " + csvPath);
            searchField.clear();
            searchField.setPromptText("Error: CSV file missing!");
            return;
        } catch (IOException e) {
            System.err.println("Error reading defaultsites.csv: " + e.getMessage());
        }

        if (found) {
            // Reposition the Gluon MapView using MapPoint(Latitude, Longitude)
            MapPoint targetPoint = new MapPoint(targetLat, targetLon);
            this.mapView.setCenter(targetPoint);
            searchField.clear(); 
            searchField.setPromptText("Search your bubble...");
            System.out.println("Moved to: " + matchName);
        } else {
            // Visual error handling inside the application UI
            if (searchField.getParent() instanceof javafx.scene.layout.StackPane) {
                javafx.scene.layout.StackPane container = (javafx.scene.layout.StackPane) searchField.getParent();
                
                // Apply error CSS style classes
                container.getStyleClass().add("search-container-error");
                searchField.getStyleClass().add("search-input-error");
                
                searchField.clear();
                searchField.setPromptText("Place '" + query + "' not found !");
                
                // Revert to original input styling after 1.5 seconds
                javafx.animation.PauseTransition delay = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1.5));
                delay.setOnFinished(e -> {
                    container.getStyleClass().remove("search-container-error");
                    searchField.getStyleClass().remove("search-input-error");
                    searchField.setPromptText("Search your bubble...");
                });
                delay.play();
            } else {
                searchField.clear();
                searchField.setPromptText("Place '" + query + "' not found !");
            }
        }
    }
}