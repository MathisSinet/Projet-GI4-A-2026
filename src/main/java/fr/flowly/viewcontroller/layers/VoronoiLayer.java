package fr.flowly.viewcontroller.layers;

import com.gluonhq.maps.MapLayer;

import fr.flowly.core.MapManager;
import fr.flowly.geometry.Point;
import fr.flowly.geometry.VoronoiCell;
import fr.flowly.geometry.VoronoiSite;
import fr.flowly.viewcontroller.MapController;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

import java.util.ArrayList;
import java.util.List;

public class VoronoiLayer extends MapLayer {

    private final List<VoronoiSite> sites = new ArrayList<>();
    private final List<Polygon> polygons = new ArrayList<>();
    // Reference to the controller
    private final MapController mainController;

    public VoronoiLayer(MapController controller) {
        this.mainController = controller;
    }

    /**
     * Loads Voronoi cells from a MapManager
     * @param mapManager map manager
     */
    public void loadItems(MapManager mapManager) {
        clear();
        for (VoronoiSite site : mapManager.getSites().values()) {
            if (mapManager.isSiteMatchingFilters(site, mainController.getDB()) && site.getCell() != null) {
                addCell(site);
            }
        }
    }

    /**
     * Adds a Voronoi cell polygon to the layer
     * @param site site owning the cell
     */
    public void addCell(VoronoiSite site) {
        Polygon polygon = new Polygon();
        polygon.setFill(Color.web("#7cd399", 0));
        polygon.setStroke(Color.web("#1e3d2f"));
        polygon.setStrokeWidth(1.5);
        polygon.setMouseTransparent(true);

        sites.add(site);
        polygons.add(polygon);
        this.getChildren().add(polygon);
        markDirty();
    }

    /**
     * Clears the layer
     */
    public void clear() {
        this.getChildren().clear();
        sites.clear();
        polygons.clear();
        markDirty();
    }

    @Override
    protected void layoutLayer() {
        for (int i = 0; i < sites.size(); i++) {
            VoronoiSite site = sites.get(i);
            Polygon polygon = polygons.get(i);
            
            VoronoiCell cell = site.getCell();
            List<Point> vertices = cell.getCellVertices();

            polygon.getPoints().clear();
            if (vertices == null || vertices.isEmpty()) {
                polygon.setVisible(false);
                continue;
            }

            for (Point vertex : vertices) {
                Point2D mapPoint = getMapPoint(vertex.getY(), vertex.getX());
                if (mapPoint != null) {
                    polygon.getPoints().addAll(mapPoint.getX(), mapPoint.getY());
                }
            }

            polygon.setVisible(!polygon.getPoints().isEmpty());
        }
    }
}
