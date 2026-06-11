package fr.flowly.viewcontroller;

import com.gluonhq.maps.MapLayer;
import fr.flowly.core.MapManager;
import fr.flowly.geometry.DelaunayTriangle;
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
        for (DelaunayTriangle triangle : mapManager.getTriangles()) {
            addTriangle(triangle);
        }
    }

    public void addTriangle(DelaunayTriangle triangle) {
        triangles.add(triangle);

        Circle centerDot = new Circle(5);
        centerDot.setFill(Color.web("#9ca3af"));
        centerDot.setStroke(Color.web("#6b7280"));
        centerDot.setStrokeWidth(1.5);
        centerDot.setEffect(new DropShadow(7, Color.web("#9ca3af", 0.4)));
        centerDot.setPickOnBounds(false);

        Circle circumcircle = new Circle();
        circumcircle.setFill(Color.TRANSPARENT);
        circumcircle.setStroke(Color.web("#9ca3af"));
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

            Point2D radiusPoint = getMapPoint(triangle.getCenter().getY() + triangle.getRadius(), triangle.getCenter().getX());
            if (radiusPoint == null) {
                triangleGroup.setVisible(false);
                continue;
            }

            double pixelRadius = Math.abs(radiusPoint.getY() - centerMapPoint.getY());
            if (Double.isNaN(pixelRadius) || pixelRadius <= 0) {
                triangleGroup.setVisible(false);
                continue;
            }

            triangleGroup.setVisible(true);
            centerDot.setTranslateX(centerMapPoint.getX());
            centerDot.setTranslateY(centerMapPoint.getY());
            circumcircle.setCenterX(centerMapPoint.getX());
            circumcircle.setCenterY(centerMapPoint.getY());
            circumcircle.setRadius(pixelRadius);
        }
    }
}
