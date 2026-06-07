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
    
    // Référence vers le contrôleur pour l'envoi des signaux de survol
    private MapController mainController;

    public BubbleLayer() {
        // Manage the map
    }

    /**
     * Permet au MapController de se lier au calque lors de son initialisation
     * @param controller le contrôleur de la carte
     */
    public void setMainController(MapController controller) {
        this.mainController = controller;
    }

    /**
     * Loads points from a MapManager
     * @param mapManager map manager
     */
    public void loadItems(MapManager mapManager) {
        clear();
        for (VoronoiSite site: mapManager.getSites().values()) {
            addPoint(new MapPoint(site.getY(), site.getX()));
        }
    }

    /**
     * Adds a point to the bubble layer
     * @param point point to add
     */
    public void addPoint(MapPoint point) {
        points.add(point);
        
        // Create bubble in pur JavaFX
        Circle circle = new Circle(10);
        circle.setFill(Color.web("#7cd399"));
        circle.setStroke(Color.web("#1e3d2f"));
        circle.setStrokeWidth(2);

        // Glowly effect
        DropShadow glow = new DropShadow();
        glow.setColor(Color.web("#7cd399"));
        glow.setRadius(15);
        glow.setSpread(0.5);
        circle.setEffect(glow);



        circle.setOnMouseEntered(event -> {
            circle.setFill(Color.web("#5ce1e6")); 
            if (mainController != null) {
                mainController.updateAndShowPopup(
                    "Exemple", 
                    "Exemple", 
                    "Lat: " + String.format("%.4f", point.getLatitude()), 
                    "Lon: " + String.format("%.4f", point.getLongitude())
                );
            }
        });

        circle.setOnMouseExited(event -> {
            circle.setFill(Color.web("#7cd399")); 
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