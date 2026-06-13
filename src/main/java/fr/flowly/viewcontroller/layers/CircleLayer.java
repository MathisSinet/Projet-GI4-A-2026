package fr.flowly.viewcontroller.layers;

import com.gluonhq.maps.MapLayer;
import fr.flowly.core.MapManager;
import fr.flowly.geometry.DelaunayTriangle;
import fr.flowly.viewcontroller.MapController;
import javafx.geometry.Point2D;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.Group;

import java.util.ArrayList;
import java.util.List;

public class CircleLayer extends MapLayer {

    private final List<DelaunayTriangle> triangles = new ArrayList<>();
    private final List<Circle> centers = new ArrayList<>();
    private final List<Circle> circumcircles = new ArrayList<>();
    private final List<Group> triangleGroups = new ArrayList<>();
    private final MapController mainController;

    public CircleLayer(MapController controller) {
        this.mainController = controller;
    }

    public void loadItems(MapManager mapManager) {
        clear();
        for (DelaunayTriangle triangle : mapManager.getFilteredTriangles()) {
            addTriangle(triangle);
        }
    }

    public void addTriangle(DelaunayTriangle triangle) {
        triangles.add(triangle);

        Circle centerDot = new Circle(5);
        centerDot.setCenterX(0);
        centerDot.setCenterY(0);
        centerDot.setFill(Color.web("#9ca3af"));
        centerDot.setStroke(Color.web("#6b7280"));
        centerDot.setStrokeWidth(1.5);
        centerDot.setEffect(new DropShadow(7, Color.web("#9ca3af", 0.4)));
        centerDot.setPickOnBounds(false);

        Circle circumcircle = new Circle();
        circumcircle.setCenterX(0);
        circumcircle.setCenterY(0);
        circumcircle.setFill(Color.TRANSPARENT);
        circumcircle.setStroke(Color.web("#ff0000"));
        circumcircle.setStrokeWidth(1.5);
        circumcircle.setOpacity(0.75);
        circumcircle.setMouseTransparent(true);

        Group triangleGroup = new Group(circumcircle, centerDot);

        centerDot.setOnMouseEntered(event -> {
            centerDot.setFill(Color.web("#6b7280"));
            circumcircle.setStrokeWidth(4.);
            mainController.updateAndShowDelaunayPopup(triangle);
        });

        centerDot.setOnMouseExited(event -> {
            centerDot.setFill(Color.web("#9ca3af"));
            circumcircle.setStrokeWidth(1.5);
            mainController.hideDelaunayPopup();
        });

        triangleGroups.add(triangleGroup);
        centers.add(centerDot);
        circumcircles.add(circumcircle);
        this.getChildren().add(triangleGroup);
        markDirty();
    }

    public void clear() {
        this.getChildren().clear();
        triangles.clear();
        centers.clear();
        circumcircles.clear();
        triangleGroups.clear();
        markDirty();
    }

    @Override
    protected void layoutLayer() {
        for (int i = 0; i < triangles.size(); i++) {
            DelaunayTriangle triangle = triangles.get(i);
            Group triangleGroup = triangleGroups.get(i);
            Circle centerDot = centers.get(i);
            Circle circumcircle = circumcircles.get(i);

            Point2D centerMapPoint = getMapPoint(triangle.getCenter().getY(), triangle.getCenter().getX());
            if (centerMapPoint == null) {
                triangleGroup.setVisible(false);
                continue;
            }

            // Sample a few points on the circumcircle in geographic coordinates,
            // then use the average pixel distance to compute the display radius.
            double centerLon = triangle.getCenter().getX();
            double centerLat = triangle.getCenter().getY();
            double radius = triangle.getRadius();

            int sampleCount = 8;
            double totalPixelRadius = 0;
            int validSamples = 0;
            for (int sample = 0; sample < sampleCount; sample++) {
                double theta = 2 * Math.PI * sample / sampleCount;
                double sampleLon = centerLon + radius * Math.cos(theta);
                double sampleLat = centerLat + radius * Math.sin(theta);
                Point2D samplePixel = getMapPoint(sampleLat, sampleLon);
                if (samplePixel == null) {
                    continue;
                }
                totalPixelRadius += centerMapPoint.distance(samplePixel);
                validSamples++;
            }

            if (validSamples < 4) {
                triangleGroup.setVisible(false);
                continue;
            }

            double pixelRadius = totalPixelRadius / validSamples;
            if (Double.isNaN(pixelRadius) || pixelRadius <= 0) {
                triangleGroup.setVisible(false);
                continue;
            }

            triangleGroup.setVisible(true);
            triangleGroup.setTranslateX(centerMapPoint.getX());
            triangleGroup.setTranslateY(centerMapPoint.getY());
            centerDot.setCenterX(0);
            centerDot.setCenterY(0);
            circumcircle.setCenterX(0);
            circumcircle.setCenterY(0);
            circumcircle.setRadius(pixelRadius);
        }
    }
}
