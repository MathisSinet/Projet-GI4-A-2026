package fr.flowly.viewcontroller.layers;

import com.gluonhq.maps.MapLayer;
import com.gluonhq.maps.MapPoint;

import fr.flowly.core.MapManager;
import fr.flowly.geometry.VoronoiSite;
import fr.flowly.viewcontroller.MapController;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.effect.DropShadow;
import java.util.ArrayList;
import java.util.List;

/**
 * MapLayer for the bubbles that represent the sites on the map
 */
public class BubbleLayer extends MapLayer {

    /** List of map points for the sites */
    private final List<MapPoint> points = new ArrayList<>();
    /** List of circles for the bubbles */
    private final List<Circle> circles = new ArrayList<>();

    /** Pixel offset when dragging a site */
    private Point2D dragOffset;
    /** Origin pixel when dragging a site */
    private Point2D dragOriginPixel;
    /** Origin latitude when dragging */
    private double dragOriginLatitude;
    /** Origin longitude when dragging */
    private double dragOriginLongitude;
    /** Site that is currently dragged */
    private VoronoiSite draggedSite;
    
    /** Reference to the map controller */
    private final MapController mainController;

    /**
     * Initializes the layer
     * @param controller Reference to the map controller
     */
    public BubbleLayer(MapController controller) {
        this.mainController = controller;
    }

    /**
     * Loads sites from a MapManager
     * @param mapManager map manager
     */
    public void loadItems(MapManager mapManager) {
        clear();
        for (VoronoiSite site: mapManager.getFilteredSites().values()) {

            addSite(site);
        }
    }

    /**
     * Adds a site to the bubble layer
     * @param site site to add
     */
    public void addSite(VoronoiSite site) {
        MapPoint point = new MapPoint(site.getY(), site.getX());

        points.add(point);
        
        // Determine base color according to capacity thresholds
        final Color baseColor;
        double occupancy = mainController.getMapManager().getOccupancyForCell(site.getId());

        if (occupancy >= 0.80) {
            baseColor = Color.web("#e57373"); // Red for 80% or more
        } else if (occupancy >= 0.50) {
            baseColor = Color.web("#f3e5ab"); // Orange for 50% to 79%
        } else {
            baseColor = Color.web("#7cd399"); // Green default
        }
        
        // Create bubble in pure JavaFX
        Circle circle = new Circle(10);
        circle.setFill(baseColor);
        circle.setStroke(Color.web("#1e3d2f"));
        circle.setStrokeWidth(2);

        // Glowly effect matched to the calculated base color
        DropShadow glow = new DropShadow();
        glow.setColor(baseColor);
        glow.setRadius(15);
        glow.setSpread(0.5);
        circle.setEffect(glow);

        circle.setOnMouseEntered(event -> {
            if (!mainController.isDragModeActive()) {
                circle.setFill(Color.web("#5ce1e6")); 
                mainController.updateAndShowPopup(site);
            }
        });

        circle.setOnMouseExited(event -> {
            circle.setFill(baseColor);
            if (!mainController.isDragModeActive()) {
                circle.setFill(baseColor); 
                mainController.hidePopup(); 
            }
        });

        circle.setOnMousePressed(event -> {
            if (!mainController.isDragModeActive()) {
                return;
            }
            Point2D mouseLayerPoint = this.sceneToLocal(event.getSceneX(), event.getSceneY());
            Point2D originPixel = getMapPoint(site.getY(), site.getX());
            if (originPixel == null) {
                return;
            }
            dragOriginPixel = originPixel;
            dragOriginLatitude = site.getY();
            dragOriginLongitude = site.getX();
            dragOffset = mouseLayerPoint.subtract(originPixel);
            draggedSite = site;
            event.consume();
        });

        circle.setOnMouseDragged(event -> {
            if (!mainController.isDragModeActive() || draggedSite != site || dragOriginPixel == null) {
                return;
            }
            Point2D mouseLayerPoint = this.sceneToLocal(event.getSceneX(), event.getSceneY());
            Point2D targetPixel = mouseLayerPoint.subtract(dragOffset);
            Point2D pixelDelta = targetPixel.subtract(dragOriginPixel);

            circle.setTranslateX(targetPixel.getX());
            circle.setTranslateY(targetPixel.getY());

            Point2D latLonDelta = pixelDeltaToLatLon(pixelDelta.getX(), pixelDelta.getY(), dragOriginLatitude, dragOriginLongitude);
            double newLongitude = dragOriginLongitude + latLonDelta.getX();
            double newLatitude = dragOriginLatitude + latLonDelta.getY();
            site.setX(newLongitude);
            site.setY(newLatitude);
            point.update(newLatitude, newLongitude);
            event.consume();
        });

        circle.setOnMouseReleased(event -> {
            if (draggedSite == site) {
                draggedSite = null;
                dragOffset = null;
                dragOriginPixel = null;
                mainController.getMapManager().moveSite(site.getId(), site.getX(), site.getY());
                mainController.reloadLayers();
            }
        });

        circles.add(circle);
        this.getChildren().add(circle);
        markDirty();
    }

    /**
     * Clears the layer
     */
    public void clear() {
        this.getChildren().clear();
        points.clear();
        circles.clear();
        markDirty();
    }

    /**
     * Layouts the layer on the map (technical method for Gluon)
     */
    @Override
    protected void layoutLayer() {
        for (int i = 0; i < points.size(); i++) {
            MapPoint point = points.get(i);
            Circle circle = circles.get(i);
            
            // Conversion of coordinates GPS in pixels
            Point2D mapPoint = getMapPoint(point.getLatitude(), point.getLongitude());
            
            if (mapPoint != null) {
                circle.setTranslateX(mapPoint.getX());
                circle.setTranslateY(mapPoint.getY());
            }
        }
    }

    /**
     * Converts a pixel offset into lat/lon offset
     * @param deltaX x pixel offset
     * @param deltaY y pixel offset
     * @param latitude original latitude
     * @param longitude original longitude
     * @return a point representing the lat/lon offset (x for longitude)
     */
    private Point2D pixelDeltaToLatLon(double deltaX, double deltaY, double latitude, double longitude) {
        double epsilon = 1e-4;
        Point2D origin = getMapPoint(latitude, longitude);
        Point2D latPoint = getMapPoint(latitude + epsilon, longitude);
        Point2D lonPoint = getMapPoint(latitude, longitude + epsilon);

        if (origin == null || latPoint == null || lonPoint == null) {
            return new Point2D(0, 0);
        }

        double dx_dlat = latPoint.getX() - origin.getX();
        double dy_dlat = latPoint.getY() - origin.getY();
        double dx_dlon = lonPoint.getX() - origin.getX();
        double dy_dlon = lonPoint.getY() - origin.getY();

        double det = dx_dlat * dy_dlon - dx_dlon * dy_dlat;
        if (Math.abs(det) < 1e-12) {
            return new Point2D(0, 0);
        }

        double dLat = (dy_dlon * deltaX - dx_dlon * deltaY) / det * epsilon;
        double dLon = (-dy_dlat * deltaX + dx_dlat * deltaY) / det * epsilon;
        return new Point2D(dLon, dLat);
    }
}