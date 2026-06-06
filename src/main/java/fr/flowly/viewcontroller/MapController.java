package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import javafx.fxml.FXML;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.StackPane;

import com.gluonhq.maps.MapView;
import com.gluonhq.maps.MapPoint;

public class MapController extends BaseController {
    @FXML private StackPane mapRootPane; 

    public MapController(AppContext app) {
        super(app);
    }

    @FXML
    public void initialize() {
        MapView mapView = new MapView();

        // 1. Center the map on Tokyo
        MapPoint tokyoCenter = new MapPoint(35.6762, 139.6503);
        mapView.setCenter(tokyoCenter);
        mapView.setZoom(12);

        // 2. Create bubble
        BubbleLayer bubbleLayer = new BubbleLayer();

        // 3. coordinate
        // TODO this is temporary
        bubbleLayer.addPoint(new MapPoint(35.6586, 139.7454)); 
        bubbleLayer.addPoint(new MapPoint(35.6895, 139.6917)); 
        bubbleLayer.addPoint(new MapPoint(35.6620, 139.7038));

        // 4. Add bubble
        mapView.addLayer(bubbleLayer);

        // 5. Show map
        mapRootPane.getChildren().add(mapView);
    }
}
