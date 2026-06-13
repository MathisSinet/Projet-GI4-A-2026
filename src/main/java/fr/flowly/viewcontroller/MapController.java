package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import fr.flowly.geometry.DelaunayTriangle;
import fr.flowly.geometry.VoronoiSite;
import fr.flowly.viewcontroller.layers.*;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.control.TextField;

import com.gluonhq.maps.MapView;
import com.gluonhq.maps.MapPoint;

/**
 * Controller for the Map view
 */
public class MapController extends BaseController {
    /** Root pane of the map */
    @FXML private StackPane mapRootPane; 

    /** Container of the search bar */
    @FXML private StackPane searchContainer;
    /** Search field */
    @FXML private TextField searchField;

    /** Hover popup for Voronoi stats */
    @FXML private StackPane hoverPopupOverlay;
    /** Name field for Voronoi popup */
    @FXML private Label popupNameLabel;
    /** Type field for Voronoi popup */
    @FXML private Label popupTypeLabel;
    /** Tourists field for Voronoi popup */
    @FXML private Label popupTouristsLabel;
    /** Latitude label for Voronoi popup */
    @FXML private Label popupLatLabel;
    /** Longitude label for Voronoi popup */
    @FXML private Label popupLonLabel;
    /** Area label for Voronoi popup */
    @FXML private Label popupAreaLabel;
    /** Distance group for Voronoi popup */
    @FXML private HBox popupDistanceGroup;
    /** Distance label for Voronoi popup */
    @FXML private Label popupDistanceLabel;

    /** Hover popup for Delaunay stats */
    @FXML private StackPane hoverDelaunayPopupOverlay;
    /** Imbalance label for Delaunay popup */
    @FXML private Label popupImbalanceLabel;
    
    /** Delaunay layer toggle */
    @FXML private Button delaunayToggle;
    /** Circle layer toggle */
    @FXML private Button circleToggle;
    /** Tourist layer toggle */
    @FXML private Button touristToggle;
    /** Link layer toggle */
    @FXML private Button linkToggle;
    /** Drag mode toggle */
    @FXML private Button dragToggle;
    
    /** Map view */
    private MapView mapView;
    /** Bubble map layer */
    private BubbleLayer bubbleLayer;
    /** Voronoi map layer */
    private VoronoiLayer voronoiLayer;
    /** Toursit map layer */
    private TouristLayer touristLayer;
    /** User tourist map layer */
    private UserTouristLayer userTouristLayer;
    /** Delaunay map layer */
    private DelaunayLayer delaunayLayer;
    /** Circle layer */
    private CircleLayer circleLayer;
    /** Line layer */
    private LineLayer lineLayer;

    /** Whether drag mode is active */
    private boolean dragMode;

    /**
     * Constructor for MapController
     * @param app app context
     */
    public MapController(AppContext app) {
        super(app);
    }

    /**
     * Returns true if site drag mode debug feature is active
     * @return true if site drag mode is active
     */
    public boolean isDragModeActive() {
        return dragMode;
    }

    /**
     * Initializes the view
     */
    @FXML
    public void initialize() {
        this.mapView = new MapView();

        // 1. Center the map on Kyoto
        MapPoint kyotoCenter = new MapPoint(35.0116, 135.7681);
        mapView.setCenter(kyotoCenter);
        mapView.setZoom(14);
        

        // 2. Create layers
        bubbleLayer = new BubbleLayer(this);
        voronoiLayer = new VoronoiLayer();
        touristLayer = new TouristLayer();
        userTouristLayer = new UserTouristLayer(this);
        delaunayLayer = new DelaunayLayer();
        circleLayer = new CircleLayer(this);
        lineLayer = new LineLayer();
        delaunayLayer.setVisible(false);
        circleLayer.setVisible(false);
        lineLayer.setVisible(false);

        // 3. Initialize toggles
        linkToggle.setVisible(getSessionManager().isAdminConnected());
        dragToggle.setVisible(getSessionManager().isAdminConnected());
        touristToggle.getStyleClass().add("toggle-button-active");
        dragMode = false;

        // 4. Load layers
        reloadLayers();

        // 5. Add layers
        mapView.addLayer(lineLayer);
        mapView.addLayer(circleLayer);
        mapView.addLayer(bubbleLayer);
        mapView.addLayer(voronoiLayer);
        mapView.addLayer(delaunayLayer);
        mapView.addLayer(touristLayer);
        mapView.addLayer(userTouristLayer);
        mapRootPane.getChildren().add(mapView);

        // 6. Center the map if the user arrived here from the search history page
        centerMapOnPendingHistoryLocation();
    }

    /**
     * Updates and shows the Voronoi zone stats popup
     * @param site Voronoi site
     */
    public void updateAndShowPopup(VoronoiSite site) {
        popupNameLabel.setText(site.getName());
        popupTypeLabel.setText(getMapManager().getManagerTypeForSite(site.getId(), getDB()).toString());
        popupTouristsLabel.setText(getMapManager().getTouristCountForCell(site.getId()) + " / " + site.getMaxCapacity());
        popupLatLabel.setText(String.format("%.4f", site.getY()));
        popupLonLabel.setText(String.format("%.4f", site.getX()));
        popupAreaLabel.setText(String.format("%.4f", site.getCell().getMapArea()) + " km²");
        if (getSessionManager().isTouristConnected()
            && getMapManager().getTouristMap().containsKey(getSessionManager().getTourist().getId())) {
            popupDistanceGroup.setVisible(true);
            popupDistanceLabel.setText(String.format("%.4f",
                getMapManager().getTouristMap().get(getSessionManager().getTourist().getId()).distanceMap(site)
            ) + " km");
        }
        else {
            popupDistanceGroup.setVisible(false);
        }
        
        hoverPopupOverlay.setVisible(true);
    }

    /**
     * Updates and shows the Delaunay triangle stats popup
     * @param triangle Delaunay triangle
     */
    public void updateAndShowDelaunayPopup(DelaunayTriangle triangle) {
        String text;
        double imbalance = getMapManager().getTriangleImbalance(triangle);
        if (imbalance < 0.1) {
            text = "Low";
        } else if (imbalance < 0.2) {
            text = "Medium";
        } else {
            text = "High";
        }
        popupImbalanceLabel.setText(text);
        hoverDelaunayPopupOverlay.setVisible(true);
    }

    /**
     * Hides the Voronoi popup
     */
    public void hidePopup() {
        hoverPopupOverlay.setVisible(false);
    }

    /**
     * Hides the Delaunay popup
     */
    public void hideDelaunayPopup() {
        hoverDelaunayPopupOverlay.setVisible(false);
    }

    /**
     * Reloads the different map layers after a map update
     */
    public void reloadLayers() {
        bubbleLayer.loadItems(getMapManager());
        voronoiLayer.loadItems(getMapManager());
        touristLayer.loadItems(getMapManager());
        userTouristLayer.loadItems(getMapManager());
        delaunayLayer.loadItems(getMapManager());
        circleLayer.loadItems(getMapManager());
        lineLayer.loadItems(getMapManager());
    }

    /**
     * Finds a site in the map manager with a name match
     * @param query site name to search
     * @return a site with a name match, or null if no match
     */
    private VoronoiSite findSiteByQuery(String query) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        if (normalizedQuery.isEmpty()) {
            return null;
        }

        for (VoronoiSite site : getMapManager().getSites().values()) {
            String placeName = site.getName().trim().toLowerCase();
            if (placeName.contains(normalizedQuery)) {
                return site;
            }
        }

        return null;
    }

    /**
     * Centers the map on the given site
     * @param site site to center to
     */
    private void centerMapOnSite(VoronoiSite site) {
        if (site == null) {
            return;
        }
        MapPoint targetPoint = new MapPoint(site.getY(), site.getX());
        this.mapView.setCenter(targetPoint);
    }

    /**
     * Center the map on the pending history location located in the app context
     */
    private void centerMapOnPendingHistoryLocation() {
        String pendingQuery = getCenterMapSearchQuery();
        if (pendingQuery == null || pendingQuery.isBlank()) {
            return;
        }

        VoronoiSite site = findSiteByQuery(pendingQuery);
        if (site != null) {
            centerMapOnSite(site);
        }

        setCenterMapSearchQuery(null);
    }
    
    /**
     * Handles the click event on the Delaunay toggle.
     * * @param event the action event triggered by the button click
     */
    @FXML
    private void handleDelaunayToggleAction(ActionEvent event) {
        boolean visible = !delaunayLayer.isVisible();
        delaunayLayer.setVisible(visible);
        if (visible) {
            if (!delaunayToggle.getStyleClass().contains("toggle-button-active")) {
                delaunayToggle.getStyleClass().add("toggle-button-active");
            }
        } else {
            delaunayToggle.getStyleClass().remove("toggle-button-active");
        }
    }

    /**
     * Handles the click event on the Circle toggle.
     * * @param event the action event triggered by the button click
     */
    @FXML
    private void handleCircleToggleAction(ActionEvent event) {
        boolean visible = !circleLayer.isVisible();
        circleLayer.setVisible(visible);
        if (visible) {
            if (!circleToggle.getStyleClass().contains("toggle-button-active")) {
                circleToggle.getStyleClass().add("toggle-button-active");
            }
        } else {
            circleToggle.getStyleClass().remove("toggle-button-active");
        }
    }

    /**
     * Handles the click event on the Tourist toggle.
     * * @param event the action event triggered by the button click
     */
    @FXML
    private void handleTouristToggleAction(ActionEvent event) {
        boolean visible = !touristLayer.isVisible();
        touristLayer.setVisible(visible);
        if (visible) {
            if (!touristToggle.getStyleClass().contains("toggle-button-active")) {
                touristToggle.getStyleClass().add("toggle-button-active");
            }
        } else {
            touristToggle.getStyleClass().remove("toggle-button-active");
        }
    }

    /**
     * Handles the click event on the Line toggle.
     * * @param event the action event triggered by the button click
     */
    @FXML
    private void handleLinkToggleAction(ActionEvent event) {
        boolean visible = !lineLayer.isVisible();
        lineLayer.setVisible(visible);
        if (visible) {
            if (!linkToggle.getStyleClass().contains("toggle-button-active")) {
                linkToggle.getStyleClass().add("toggle-button-active");
            }
        } else {
            linkToggle.getStyleClass().remove("toggle-button-active");
        }
    }

    /**
     * Handles the click event on the drag site mode toggle.
     * * @param event the action event triggered by the button click
     */
    @FXML
    private void handleDragToggleAction(ActionEvent event) {
        dragMode = !dragMode;
        if (dragMode) {
            if (!dragToggle.getStyleClass().contains("toggle-button-active")) {
                dragToggle.getStyleClass().add("toggle-button-active");
            }
        } else {
            dragToggle.getStyleClass().remove("toggle-button-active");
        }
    }
    
    /**
     * Handles the search action by scanning the defaultsites.csv file inside the root data folder.
     * @param event the action event triggered
     */
    @FXML
    private void handleSearchAction(ActionEvent event) {
        String query = searchField.getText().trim().toLowerCase();

        if (query.isEmpty()) {
            return;
        }

        VoronoiSite foundSite = findSiteByQuery(query);

        if (foundSite != null) {
            // Reposition the Gluon MapView using MapPoint(Latitude, Longitude)
            centerMapOnSite(foundSite);
            searchField.clear(); 
            searchField.setPromptText("Search your bubble...");

            if (getSessionManager().isTouristConnected()) {
                getDB().addHistoryForTourist(getSessionManager().getTourist().getId(), foundSite.getId());
            }
        } else {
            // Apply error CSS style classes
            searchContainer.getStyleClass().add("search-container-error");
            searchField.getStyleClass().add("search-input-error");
            
            searchField.clear();
            searchField.setPromptText("Place '" + query + "' not found !");
            
            // Revert to original input styling after 1.5 seconds
            PauseTransition delay = new PauseTransition(javafx.util.Duration.seconds(1.5));
            delay.setOnFinished(e -> {
                searchContainer.getStyleClass().remove("search-container-error");
                searchField.getStyleClass().remove("search-input-error");
                searchField.setPromptText("Search your bubble...");
            });
            delay.play();
        }
    }
}