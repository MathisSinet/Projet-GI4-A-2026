package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import javafx.fxml.FXML;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.StackPane;

import com.gluonhq.maps.MapView;
import com.gluonhq.maps.MapPoint;

public class MapController extends BaseController {
    private static final double MIN_ZOOM = 5;
    private static final double MAX_ZOOM = 20;

    @FXML private StackPane mapRootPane; 

    public MapController(AppContext app) {
        super(app);
    }

    private double getMinLat() {
        return getMapManager().getMinY();
    }
    private double getMaxLat() {
        return getMapManager().getMaxY();
    }
    private double getMinLon() {
        return getMapManager().getMinX();
    }
    private double getMaxLon() {
        return getMapManager().getMaxX();
    }

    private void clampView(MapView mapView) {
        MapPoint c = mapView.getCenter();

        double lat = c.getLatitude();
        double lon = c.getLongitude();

        double clampedLat = Math.max(getMinLat(), Math.min(getMaxLat(), lat));
        double clampedLon = Math.max(getMinLon(), Math.min(getMaxLon(), lon));

        if (clampedLat != lat || clampedLon != lon) {
            mapView.setCenter(new MapPoint(clampedLat, clampedLon));
        }

        System.out.println(lat);
        System.out.println("... " + mapView.getCenter().getLatitude());

        double z = mapView.getZoom();
        if (z < MIN_ZOOM) mapView.setZoom(MIN_ZOOM);
        if (z > MAX_ZOOM) mapView.setZoom(MAX_ZOOM);
    }

    @FXML
    public void initialize() {
        MapView mapView = new MapView();

        // 1. Center the map on Tokyo
        MapPoint tokyoCenter = new MapPoint(35.6762, 139.6503);
        mapView.setCenter(tokyoCenter);
        mapView.setZoom(12);

        // Restrict moving the map
        // TODO fix this, it doesn't work
        mapView.addEventFilter(ScrollEvent.SCROLL, e -> clampView(mapView));
        mapView.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> clampView(mapView));
        mapView.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> clampView(mapView));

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
