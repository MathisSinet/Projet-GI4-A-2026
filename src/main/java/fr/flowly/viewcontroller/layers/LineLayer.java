package fr.flowly.viewcontroller.layers;

import com.gluonhq.maps.MapLayer;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

import fr.flowly.core.MapManager;
import fr.flowly.geometry.TouristPoint;
import fr.flowly.geometry.VoronoiSite;

import java.util.ArrayList;
import java.util.List;

public class LineLayer extends MapLayer {
    private final List<TouristPoint> tourists = new ArrayList<>();
    private final List<Line> lines = new ArrayList<>();

    public LineLayer() { }

    /**
     * Loads items from a MapManager
     * @param mapManager map manager
     */
    public void loadItems(MapManager mapManager) {
        clear();
        for (TouristPoint tourist : mapManager.getTourists()) {
            addTouristConnection(tourist);
        }
    }

    private void addTouristConnection(TouristPoint tourist) {
        tourists.add(tourist);
        Line line = createConnectionLine();
        lines.add(line);
        this.getChildren().add(line);
        markDirty();
    }

    private Line createConnectionLine() {
        Line line = new Line();
        line.setStroke(Color.web("#000000"));
        line.setStrokeWidth(1.3);
        line.setOpacity(0.85);
        line.setMouseTransparent(true);
        return line;
    }

    /**
     * Clears the layer
     */
    public void clear() {
        this.getChildren().clear();
        tourists.clear();
        lines.clear();
        markDirty();
    }

    @Override
    protected void layoutLayer() {
        for (int i = 0; i < tourists.size(); i++) {
            TouristPoint tourist = tourists.get(i);
            Line line = lines.get(i);
            VoronoiSite closestSite = tourist.getClosestSite();

            if (closestSite == null) {
                line.setVisible(false);
                continue;
            }

            Point2D touristPoint = getMapPoint(tourist.getY(), tourist.getX());
            Point2D sitePoint = getMapPoint(closestSite.getY(), closestSite.getX());
            boolean visible = touristPoint != null && sitePoint != null;
            line.setVisible(visible);

            if (visible) {
                setLine(line, touristPoint, sitePoint);
            }
        }
    }

    private void setLine(Line line, Point2D start, Point2D end) {
        line.setStartX(start.getX());
        line.setStartY(start.getY());
        line.setEndX(end.getX());
        line.setEndY(end.getY());
    }
}
