package fr.flowly;

import javafx.fxml.FXML;

import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import com.gluonhq.maps.MapView;
import com.gluonhq.maps.MapPoint;

import javafx.scene.control.ComboBox;
import javafx.collections.FXCollections;


public class MainController {
    
    @FXML private Label welcomeText;
    @FXML private StackPane mapRootPane; 
    @FXML private ComboBox<String> historiqueCombo;
    @FXML private ComboBox<String> favorisCombo;

    @FXML
    public void initialize() {
        if (mapRootPane != null) {
            MapView mapView = new MapView();

            // 1. Center the map on Tokyo
            MapPoint tokyoCenter = new MapPoint(35.6762, 139.6503);
            mapView.setCenter(tokyoCenter);
            mapView.setZoom(12);

            // 2. Create bubble
            BubbleLayer bubbleLayer = new BubbleLayer();

            // 3. coordinate
            bubbleLayer.addPoint(new MapPoint(35.6586, 139.7454)); 
            bubbleLayer.addPoint(new MapPoint(35.6895, 139.6917)); 
            bubbleLayer.addPoint(new MapPoint(35.6620, 139.7038)); 

            // 4. Add bubble
            mapView.addLayer(bubbleLayer);

            // 5. Show map
            mapRootPane.getChildren().add(mapView);
        }
        
        
        
        if (historiqueCombo != null) {
            historiqueCombo.setItems(FXCollections.observableArrayList(
                "Lieu 1 - Tour Eiffel", 
                "Lieu 2 - Musée du Louvre", 
                "Lieu 3 - Arc de Triomphe", 
                "Lieu 4 - Sacré-Cœur"
            ));
        }

        if (favorisCombo != null) {
            favorisCombo.setItems(FXCollections.observableArrayList(
                "Lieu 1 - Tour Eiffel", 
                "Lieu 3 - Arc de Triomphe"
            ));
        }
    }

    @FXML
    protected void onViewButtonClick() {
        if (welcomeText != null) {
            welcomeText.setText("Your bubble in the chaos.");
        }
    }
    

}