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

public class MapController extends BaseController {
    @FXML private StackPane mapRootPane; 

    @FXML private StackPane searchContainer;
    @FXML private StackPane hoverPopupOverlay;
    @FXML private Label popupNameLabel;
    @FXML private Label popupTypeLabel;
    @FXML private Label popupTouristsLabel;
    @FXML private Label popupLatLabel;
    @FXML private Label popupLonLabel;
    @FXML private Label popupAreaLabel;
    @FXML private HBox popupDistanceGroup;
    @FXML private Label popupDistanceLabel;

    @FXML private StackPane hoverDelaunayPopupOverlay;
    @FXML private Label popupImbalanceLabel;
    
    @FXML private Button explorerButton;
    @FXML private Button delaunayToggle;
    @FXML private Button circleToggle;
    @FXML private Button touristToggle;
    @FXML private Button linkToggle;
    @FXML private Button dragToggle;

    @FXML private TextField searchField;
    
    private MapView mapView;
    private BubbleLayer bubbleLayer;
    private VoronoiLayer voronoiLayer;
    private TouristLayer touristLayer;
    private UserTouristLayer userTouristLayer;
    private DelaunayLayer delaunayLayer;
    private CircleLayer circleLayer;
    private LineLayer lineLayer;

    private boolean dragMode;

    public MapController(AppContext app) {
        super(app);
    }

    public boolean isDragModeActive() {
        return dragMode;
    }

    @FXML
    public void initialize() {
        this.mapView = new MapView();

        // 1. Center the map on Kyoto
        MapPoint kyotoCenter = new MapPoint(35.0116, 135.7681);
        mapView.setCenter(kyotoCenter);
        mapView.setZoom(14);
        

        // 2. Create layers
        bubbleLayer = new BubbleLayer(this);
        voronoiLayer = new VoronoiLayer(this);
        touristLayer = new TouristLayer();
        userTouristLayer = new UserTouristLayer(this);
        delaunayLayer = new DelaunayLayer();
        circleLayer = new CircleLayer(this);
        lineLayer = new LineLayer();
        delaunayLayer.setVisible(false);
        circleLayer.setVisible(false);
        lineLayer.setVisible(false);
        linkToggle.setVisible(getSessionManager().isAdminConnected());
        dragToggle.setVisible(getSessionManager().isAdminConnected());
        dragMode = false;

        // 3. Load layers
        reloadLayers();

        // 4. Add layers
        mapView.addLayer(lineLayer);
        mapView.addLayer(circleLayer);
        mapView.addLayer(bubbleLayer);
        mapView.addLayer(voronoiLayer);
        mapView.addLayer(delaunayLayer);
        mapView.addLayer(touristLayer);
        mapView.addLayer(userTouristLayer);
        mapRootPane.getChildren().add(mapView);

        centerMapOnPendingHistoryLocation();
    }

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

    public void hidePopup() {
        hoverPopupOverlay.setVisible(false);
    }

    public void hideDelaunayPopup() {
        hoverDelaunayPopupOverlay.setVisible(false);
    }

    public void reloadLayers() {
        bubbleLayer.loadItems(getMapManager());
        voronoiLayer.loadItems(getMapManager());
        touristLayer.loadItems(getMapManager());
        userTouristLayer.loadItems(getMapManager());
        delaunayLayer.loadItems(getMapManager());
        circleLayer.loadItems(getMapManager());
        lineLayer.loadItems(getMapManager());
    }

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

    private void centerMapOnSite(VoronoiSite site) {
        if (site == null) {
            return;
        }
        MapPoint targetPoint = new MapPoint(site.getY(), site.getX());
        this.mapView.setCenter(targetPoint);
    }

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
     * Handles the click event on the Delaunay button.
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
     * Handles the click event on the Circle button.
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
     * Handles the click event on the Tourist button.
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