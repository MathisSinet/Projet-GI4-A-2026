package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import javafx.fxml.FXML;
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
        VoronoiLayer voronoiLayer = new VoronoiLayer();

        // 3. coordinate
        bubbleLayer.loadItems(getMapManager());
        voronoiLayer.loadItems(getMapManager());

        // 4. Add bubble
        mapView.addLayer(bubbleLayer);
        mapView.addLayer(voronoiLayer);

        // 5. Show map
        mapRootPane.getChildren().add(mapView);
    }
}
