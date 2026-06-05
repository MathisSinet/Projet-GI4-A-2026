package fr.flowly.viewcontroller;

import fr.flowly.AppContext;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class OnboardingController extends BaseController {
    @FXML private Label welcomeText;

    public OnboardingController(AppContext app) {
        super(app);
    }

    @FXML
    public void onViewButtonClick() {
        if (welcomeText != null) {
            welcomeText.setText("Your bubble in the chaos.");
        }
    }
}
