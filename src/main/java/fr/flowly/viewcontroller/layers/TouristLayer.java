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

import java.util.ArrayList;
import java.util.List;

/**
 * MapLayer for tourists (not the currently connected tourist)
 */
public class TouristLayer extends MapLayer {

    /** Tourist points */
    private final List<TouristPoint> tourists = new ArrayList<>();
    /** Tourist icons */
    private final List<Group> icons = new ArrayList<>();
    /** Reference to the session manager */
    private final SessionManager sessionManager;

    /**
     * Initializes the layer
     */
    public TouristLayer() {
        sessionManager = SessionManager.getInstance();
    }

    /**
     * Loads tourists from a MapManager
     * @param mapManager map manager
     */
    public void loadItems(MapManager mapManager) {
        clear();
        for (TouristPoint tourist : mapManager.getTourists()) {
            if (!(sessionManager.isTouristConnected() && sessionManager.getTourist().getId() == tourist.getId())) {
                addTourist(tourist);
            }
        }
    }

    /**
     * Adds a tourist icon to the layer
     * @param tourist tourist point to add
     */
    public void addTourist(TouristPoint tourist) {
        tourists.add(tourist);

        Group icon = createTouristIcon();
        icon.setMouseTransparent(true);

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
     * Initializes a tourist icon to display
     * @return a tourist icon
     */
    private Group createTouristIcon() {
        Circle head = new Circle(0, 0, 4);
        head.setFill(Color.web("#facc15"));
        head.setStroke(Color.web("#1f2937"));
        head.setStrokeWidth(1.5);

        Line body = new Line(0, 4, 0, 14);
        Line leftArm = new Line(0, 8, -6, 12);
        Line rightArm = new Line(0, 8, 6, 12);
        Line leftLeg = new Line(0, 14, -5, 20);
        Line rightLeg = new Line(0, 14, 5, 20);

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

        return new Group(head, body, leftArm, rightArm, leftLeg, rightLeg);
    }
}
