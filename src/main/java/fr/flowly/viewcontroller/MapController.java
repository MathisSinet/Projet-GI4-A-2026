package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import fr.flowly.geometry.VoronoiSite;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.event.ActionEvent;
import javafx.scene.control.Label;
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
    @FXML private Label popupDistanceLabel;
    
    @FXML private Button explorerButton;
    @FXML private Button delaunayToggle;
    @FXML private Button linkToggle;
    @FXML private Button dragToggle;

    @FXML private TextField searchField;
    
    private MapView mapView;
    private BubbleLayer bubbleLayer;
    private VoronoiLayer voronoiLayer;
    private TouristLayer touristLayer;
    private DelaunayLayer delaunayLayer;
    private LineLayer lineLayer;
    
    private AppContext localApp;

    private boolean dragMode;

    public MapController(AppContext app) {
        super(app);
        this.localApp = app;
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
        voronoiLayer = new VoronoiLayer();
        touristLayer = new TouristLayer();
        delaunayLayer = new DelaunayLayer();
        lineLayer = new LineLayer();
        delaunayLayer.setVisible(false);
        lineLayer.setVisible(false);
        linkToggle.setVisible(getSessionManager().isAdminConnected());
        dragToggle.setVisible(getSessionManager().isAdminConnected());
        dragMode = false;

        // 3. Load layers
        reloadLayers();

        // 4. Add layers
        mapView.addLayer(lineLayer);
        mapView.addLayer(bubbleLayer);
        mapView.addLayer(voronoiLayer);
        mapView.addLayer(delaunayLayer);
        mapView.addLayer(touristLayer);
        mapRootPane.getChildren().add(mapView);
    }

    
    public void updateAndShowPopup(VoronoiSite site) {
        popupNameLabel.setText(site.getName());
        popupTypeLabel.setText("..."); // TODO
        popupTouristsLabel.setText(getMapManager().getTouristCountForCell(site.getId()) + " / " + site.getMaxCapacity());
        popupLatLabel.setText(String.format("%.4f", site.getY()));
        popupLonLabel.setText(String.format("%.4f", site.getX()));
        popupAreaLabel.setText(String.format("%.4f", site.getCell().getMapArea()) + " km²");
        popupDistanceLabel.setText("100"); // TODO
        
        hoverPopupOverlay.setVisible(true);
    }

    
    public void hidePopup() {
        hoverPopupOverlay.setVisible(false);
    }

    public void reloadLayers() {
        bubbleLayer.loadItems(getMapManager());
        voronoiLayer.loadItems(getMapManager());
        touristLayer.loadItems(getMapManager());
        delaunayLayer.loadItems(getMapManager());
        lineLayer.loadItems(getMapManager());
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
     * Handles the click event on the Line button.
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

    @FXML
    private void handleExploreAction(ActionEvent event) {
        switchTo("explore.fxml");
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

        boolean found = false;
        double targetLat = -1;
        double targetLon = -1;
        String matchName = "";

        for (VoronoiSite site: getMapManager().getSites().values()) {
            String placeName = site.getName().trim().toLowerCase();

            if (placeName.contains(query)) {
                targetLon = site.getX();
                targetLat = site.getY();
                matchName = site.getName().trim();
                found = true;
                break;
            }
        }

        if (found) {
            // Reposition the Gluon MapView using MapPoint(Latitude, Longitude)
            MapPoint targetPoint = new MapPoint(targetLat, targetLon);
            this.mapView.setCenter(targetPoint);
            searchField.clear(); 
            searchField.setPromptText("Search your bubble...");
            System.out.println("Moved to: " + matchName);
        } else {
            // Apply error CSS style classes
            searchContainer.getStyleClass().add("search-container-error");
            searchField.getStyleClass().add("search-input-error");
            
            searchField.clear();
            searchField.setPromptText("Place '" + query + "' not found !");
            
            // Revert to original input styling after 1.5 seconds
            javafx.animation.PauseTransition delay = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1.5));
            delay.setOnFinished(e -> {
                searchContainer.getStyleClass().remove("search-container-error");
                searchField.getStyleClass().remove("search-input-error");
                searchField.setPromptText("Search your bubble...");
            });
            delay.play();
        }
    }
    
    @FXML
    public void handleProfilAction() {
    	
    	fr.flowly.user.Account currentUser = this.localApp.getConnectedAccount();
    	
    	if (currentUser == null) {
    		
    		System.out.println("Vous n'êtes pas connecté");
    		switchTo("register_choice.fxml");
    	}
    	else if (currentUser instanceof fr.flowly.user.Manager) {
    		switchTo("manager_profil.fxml");
    	}
    	else {
    		switchTo("user_profil.fxml");
    	}
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
}