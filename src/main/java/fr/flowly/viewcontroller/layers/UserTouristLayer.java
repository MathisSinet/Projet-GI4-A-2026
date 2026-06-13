package fr.flowly.viewcontroller.layers;

import com.gluonhq.maps.MapLayer;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

import fr.flowly.core.MapManager;
import fr.flowly.geometry.TouristPoint;
import fr.flowly.user.SessionManager;
import fr.flowly.viewcontroller.MapController;

import java.util.ArrayList;
import java.util.List;

/**
 * MapLayer for the currently connected tourist
 */
public class UserTouristLayer extends MapLayer {

    /** Tourist points to display */
    private final List<TouristPoint> tourists = new ArrayList<>();
    /** Tourist icons */
    private final List<Group> icons = new ArrayList<>();
    /** Reference to the session manager */
    private final SessionManager sessionManager;
    /** Reference to the map manager */
    private final MapController mainController;
    /** Reference to the currently dragged tourist */
    private TouristPoint draggedTourist;
    /** Pixel offset when dragging a tourist */
    private Point2D dragOffset;
    /** Origin pixel when dragging a site */
    private Point2D dragOriginPixel;
    /** Origin latitude when dragging */
    private double dragOriginLatitude;
    /** Origin longitude when dragging */
    private double dragOriginLongitude;

    /**
     * Initializes the layer
     * @param controller Reference to the map controller
     */
    public UserTouristLayer(MapController controller) {
        this.mainController = controller;
        sessionManager = SessionManager.getInstance();
    }

    /**
     * Loads only the connected tourist from the MapManager.
     * If no tourist is connected, the layer remains empty.
     * @param mapManager map manager
     */
    public void loadItems(MapManager mapManager) {
        clear();
        if (!sessionManager.isTouristConnected()) {
            return;
        }

        int connectedTouristId = sessionManager.getTourist().getId();
        for (TouristPoint tourist : mapManager.getTourists()) {
            if (tourist.getId() == connectedTouristId) {
                addTourist(tourist);
                break;
            }
        }
    }

    /**
     * Adds a tourist icon to the layer
     * @param tourist tourist point to add
     */
    public void addTourist(TouristPoint tourist) {
        tourists.add(tourist);

        Group icon = createTouristIcon(tourist);
        icon.setMouseTransparent(false);

        icons.add(icon);
        this.getChildren().add(icon);
        markDirty();
    }

    /**
     * Clears the layer
     */
    public void clear() {
        this.getChildren().clear();
        tourists.clear();
        icons.clear();
        draggedTourist = null;
        dragOffset = null;
        dragOriginPixel = null;
        markDirty();
    }

    /**
     * Layouts the layer on the map (technical method for Gluon)
     */
    @Override
    protected void layoutLayer() {
        for (int i = 0; i < tourists.size(); i++) {
            TouristPoint tourist = tourists.get(i);
            Group icon = icons.get(i);
            Point2D mapPoint = getMapPoint(tourist.getY(), tourist.getX());

            if (mapPoint != null) {
                icon.setTranslateX(mapPoint.getX());
                icon.setTranslateY(mapPoint.getY());
            }
        }
    }

    /**
     * Creates a draggable tourist icon
     * @param tourist tourist point
     * @return a tourist draggable icon
     */
    private Group createTouristIcon(TouristPoint tourist) {
        Circle head = new Circle(0, 0, 5);
        head.setFill(Color.web("#22d3ee"));
        head.setStroke(Color.web("#1f2937"));
        head.setStrokeWidth(1.5);

        Line body = new Line(0, 5, 0, 18);
        Line leftArm = new Line(0, 10, -7, 14);
        Line rightArm = new Line(0, 10, 7, 14);
        Line leftLeg = new Line(0, 18, -6, 26);
        Line rightLeg = new Line(0, 18, 6, 26);

        body.setStroke(Color.web("#1f2937"));
        body.setStrokeWidth(2);
        leftArm.setStroke(Color.web("#1f2937"));
        leftArm.setStrokeWidth(2);
        rightArm.setStroke(Color.web("#1f2937"));
        rightArm.setStrokeWidth(2);
        leftLeg.setStroke(Color.web("#1f2937"));
        leftLeg.setStrokeWidth(2);
        rightLeg.setStroke(Color.web("#1f2937"));
        rightLeg.setStrokeWidth(2);

        Group icon = new Group(head, body, leftArm, rightArm, leftLeg, rightLeg);

        icon.setOnMousePressed(event -> {
            Point2D mouseLayerPoint = this.sceneToLocal(event.getSceneX(), event.getSceneY());
            Point2D originPixel = getMapPoint(tourist.getY(), tourist.getX());
            if (originPixel == null) {
                return;
            }
            dragOriginPixel = originPixel;
            dragOriginLatitude = tourist.getY();
            dragOriginLongitude = tourist.getX();
            dragOffset = mouseLayerPoint.subtract(originPixel);
            draggedTourist = tourist;
            event.consume();
        });

        icon.setOnMouseDragged(event -> {
            if (draggedTourist != tourist || dragOriginPixel == null) {
                return;
            }
            Point2D mouseLayerPoint = this.sceneToLocal(event.getSceneX(), event.getSceneY());
            Point2D targetPixel = mouseLayerPoint.subtract(dragOffset);
            icon.setTranslateX(targetPixel.getX());
            icon.setTranslateY(targetPixel.getY());

            Point2D pixelDelta = pixelDeltaToLatLon(
                    targetPixel.getX() - dragOriginPixel.getX(),
                    targetPixel.getY() - dragOriginPixel.getY(),
                    dragOriginLatitude, dragOriginLongitude);

            double newLongitude = dragOriginLongitude + pixelDelta.getX();
            double newLatitude = dragOriginLatitude + pixelDelta.getY();
            tourist.setX(newLongitude);
            tourist.setY(newLatitude);
            event.consume();
        });

        icon.setOnMouseReleased(event -> {
            if (draggedTourist == tourist) {
                mainController.getMapManager().moveTourist(tourist.getId(), tourist.getX(), tourist.getY());
                draggedTourist = null;
                dragOffset = null;
                dragOriginPixel = null;
                mainController.reloadLayers();
            }
            event.consume();
        });

        return icon;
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
