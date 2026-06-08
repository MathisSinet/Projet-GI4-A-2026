package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import fr.flowly.geometry.VoronoiSite;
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

public class MapController extends BaseController {
    @FXML private StackPane mapRootPane; 

    @FXML private StackPane searchContainer;
    @FXML private StackPane hoverPopupOverlay;
    @FXML private Label popupNameLabel;
    @FXML private Label popupTypeLabel;
    @FXML private Label popupTouristsLabel;
    @FXML private Label popupLatLabel;
    @FXML private Label popupLonLabel;
    @FXML private Label popupAreaLabel;
    @FXML private Label popupDistanceLabel;
    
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

    
    public void updateAndShowPopup(VoronoiSite site) {
        popupNameLabel.setText(site.getName());
        popupTypeLabel.setText("..."); // TODO
        popupTouristsLabel.setText(site.getCell().getTouristCount(getMapManager().getTourists()) + " / " + site.getMaxCapacity());
        popupLatLabel.setText(String.format("%.4f", site.getY()));
        popupLonLabel.setText(String.format("%.4f", site.getX()));
        popupAreaLabel.setText(String.format("%.4f", site.getCell().getMapArea()) + " km²");
        popupDistanceLabel.setText("100"); // TODO
        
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
        switchTo("explore.fxml");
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

        boolean found = false;
        double targetLat = -1;
        double targetLon = -1;
        String matchName = "";

        for (VoronoiSite site: getMapManager().getSites().values()) {
            String placeName = site.getName().trim().toLowerCase();

            if (placeName.contains(query)) {
                targetLon = site.getX();
                targetLat = site.getY();
                matchName = site.getName().trim();
                found = true;
                break;
            }
        }

        if (found) {
            // Reposition the Gluon MapView using MapPoint(Latitude, Longitude)
            MapPoint targetPoint = new MapPoint(targetLat, targetLon);
            this.mapView.setCenter(targetPoint);
            searchField.clear(); 
            searchField.setPromptText("Search your bubble...");
            System.out.println("Moved to: " + matchName);
        } else {
            // Apply error CSS style classes
            searchContainer.getStyleClass().add("search-container-error");
            searchField.getStyleClass().add("search-input-error");
            
            searchField.clear();
            searchField.setPromptText("Place '" + query + "' not found !");
            
            // Revert to original input styling after 1.5 seconds
            javafx.animation.PauseTransition delay = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1.5));
            delay.setOnFinished(e -> {
                searchContainer.getStyleClass().remove("search-container-error");
                searchField.getStyleClass().remove("search-input-error");
                searchField.setPromptText("Search your bubble...");
            });
            delay.play();
        }
    }
}