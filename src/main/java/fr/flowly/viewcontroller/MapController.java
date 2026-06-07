package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

import com.gluonhq.maps.MapView;
import com.gluonhq.maps.MapPoint;

public class MapController extends BaseController {
    @FXML private StackPane mapRootPane; 

    // Éléments reliés au FXML pour l'affichage des stats
    @FXML private StackPane hoverPopupOverlay;
    @FXML private Label popupNameLabel;
    @FXML private Label popupTypeLabel;
    @FXML private Label popupCapacityLabel;
    @FXML private Label popupTouristsLabel;

    public MapController(AppContext app) {
        super(app);
    }

    @FXML
    public void initialize() {
        MapView mapView = new MapView();

        // 1. Center the map on Tokyo
        MapPoint tokyoCenter = new MapPoint(35.6762, 139.6503);
        mapView.setCenter(tokyoCenter);
        mapView.setZoom(14);

        // 2. Create layers
        BubbleLayer bubbleLayer = new BubbleLayer();
        VoronoiLayer voronoiLayer = new VoronoiLayer();
        TouristLayer touristLayer = new TouristLayer();
        DelaunayLayer delaunayLayer = new DelaunayLayer();
        delaunayLayer.setVisible(false);

        // LIAISON CAPITALE : On connecte le calque au contrôleur pour qu'ils s'entendent
        bubbleLayer.setMainController(this);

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

    
    public void updateAndShowPopup(String name, String type, String capacity, String tourists) {
        if (popupNameLabel != null) popupNameLabel.setText(name);
        if (popupTypeLabel != null) popupTypeLabel.setText(type);
        if (popupCapacityLabel != null) popupCapacityLabel.setText(capacity);
        if (popupTouristsLabel != null) popupTouristsLabel.setText(tourists);
        
        if (hoverPopupOverlay != null) {
            hoverPopupOverlay.setVisible(true);
        }
    }

    
    public void hidePopup() {
        if (hoverPopupOverlay != null) {
            hoverPopupOverlay.setVisible(false);
        }
    }
}