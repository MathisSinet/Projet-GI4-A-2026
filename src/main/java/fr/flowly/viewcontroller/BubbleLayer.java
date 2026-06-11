package fr.flowly.viewcontroller;

import com.gluonhq.maps.MapLayer;
import com.gluonhq.maps.MapPoint;

import fr.flowly.core.MapManager;
import fr.flowly.geometry.VoronoiSite;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.effect.DropShadow;
import java.util.ArrayList;
import java.util.List;

public class BubbleLayer extends MapLayer {

    private final List<MapPoint> points = new ArrayList<>();
    private final List<Circle> circles = new ArrayList<>();
    
    // Reference to the controller
    private final MapController mainController;

    public BubbleLayer(MapController controller) {
        this.mainController = controller;
    }

    /**
     * Loads points from a MapManager
     * @param mapManager map manager
     */
    public void loadItems(MapManager mapManager) {
        clear();
        for (VoronoiSite site: mapManager.getSites().values()) {
            addSite(site);
        }
    }

    /**
     * Adds a point to the bubble layer
     * @param site site to add
     */
    public void addSite(VoronoiSite site) {
        MapPoint point = new MapPoint(site.getY(), site.getX());

        points.add(point);
        
        // Determine base color according to capacity thresholds
        final Color baseColor;
        double occupancy = 0.0;
        
        // Pass the global tourist list into the cell's getTouristCount method
        if (site.getMaxCapacity() > 0 && site.getCell() != null && mainController != null) {
            occupancy = (double) site.getCell().getTouristCount(mainController.getMapManager().getTourists()) / site.getMaxCapacity();
        }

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
            circle.setFill(Color.web("#5ce1e6")); 
            mainController.updateAndShowPopup(site);
        });

        circle.setOnMouseExited(event -> {
            circle.setFill(baseColor); 
            if (mainController != null) {
                mainController.hidePopup(); 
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
}