package fr.flowly.viewcontroller;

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

public class UserTouristLayer extends MapLayer {

    private final List<TouristPoint> tourists = new ArrayList<>();
    private final List<Group> icons = new ArrayList<>();
    private final SessionManager sessionManager;

    public UserTouristLayer() {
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

    private Group createTouristIcon() {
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

        return new Group(head, body, leftArm, rightArm, leftLeg, rightLeg);
    }
}
