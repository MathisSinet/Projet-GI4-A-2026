package fr.flowly.viewcontroller.layers;

import com.gluonhq.maps.MapLayer;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

import fr.flowly.core.MapManager;
import fr.flowly.geometry.DelaunayTriangle;
import fr.flowly.geometry.VoronoiSite;

import java.util.ArrayList;
import java.util.List;

public class DelaunayLayer extends MapLayer {

    private final List<DelaunayTriangle> triangles = new ArrayList<>();
    private final List<Group> triangleGroups = new ArrayList<>();

    public DelaunayLayer() {
        // Display Delaunay triangulation edges
    }

    /**
     * Loads triangles from a MapManager
     * @param mapManager map manager
     */
    public void loadItems(MapManager mapManager) {
        clear();
        for (DelaunayTriangle triangle : mapManager.getFilteredTriangles()) {
            addTriangle(triangle);
        }
    }

    /**
     * Adds a triangle to the layer
     * @param triangle triangle to add
     */
    public void addTriangle(DelaunayTriangle triangle) {
        triangles.add(triangle);

        Line edge1 = createEdgeLine();
        Line edge2 = createEdgeLine();
        Line edge3 = createEdgeLine();

        Group triangleGroup = new Group(edge1, edge2, edge3);
        triangleGroup.setMouseTransparent(true);

        triangleGroups.add(triangleGroup);
        this.getChildren().add(triangleGroup);
        markDirty();
    }

    /**
     * Clears the layer
     */
    public void clear() {
        this.getChildren().clear();
        triangles.clear();
        triangleGroups.clear();
        markDirty();
    }

    @Override
    protected void layoutLayer() {
        for (int i = 0; i < triangles.size(); i++) {
            DelaunayTriangle triangle = triangles.get(i);
            Group triangleGroup = triangleGroups.get(i);

            VoronoiSite p1 = triangle.getP1();
            VoronoiSite p2 = triangle.getP2();
            VoronoiSite p3 = triangle.getP3();

            Point2D mapPoint1 = getMapPoint(p1.getY(), p1.getX());
            Point2D mapPoint2 = getMapPoint(p2.getY(), p2.getX());
            Point2D mapPoint3 = getMapPoint(p3.getY(), p3.getX());

            boolean visible = mapPoint1 != null && mapPoint2 != null && mapPoint3 != null;
            triangleGroup.setVisible(visible);

            if (visible) {
                List<javafx.scene.Node> children = triangleGroup.getChildren();
                Line edge1 = (Line) children.get(0);
                Line edge2 = (Line) children.get(1);
                Line edge3 = (Line) children.get(2);

                setLine(edge1, mapPoint1, mapPoint2);
                setLine(edge2, mapPoint2, mapPoint3);
                setLine(edge3, mapPoint3, mapPoint1);
            }
        }
    }

    private Line createEdgeLine() {
        Line line = new Line();
        line.setStroke(Color.web("#2563eb"));
        line.setStrokeWidth(1.5);
        line.setOpacity(0.9);
        return line;
    }

    private void setLine(Line line, Point2D start, Point2D end) {
        line.setStartX(start.getX());
        line.setStartY(start.getY());
        line.setEndX(end.getX());
        line.setEndY(end.getY());
    }
}
