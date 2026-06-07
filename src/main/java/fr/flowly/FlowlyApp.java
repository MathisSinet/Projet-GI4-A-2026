package fr.flowly;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

/**
 * Main class of the {@link Application}
 */
public class FlowlyApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        final AppContext app = new AppContext();
        final NavigationManager navigationManager = new NavigationManager(stage, app);

        // 1. Load the splash screen at startup
        final FXMLLoader splashLoader = new FXMLLoader(FlowlyApp.class.getResource("splash.fxml"));
        Scene scene = new Scene(splashLoader.load(), 400, 874);
        
        stage.setTitle("Flowly");
        stage.setScene(scene);
        stage.show();

        // 2. Create a 1-second pause transition
        PauseTransition pause = new PauseTransition(Duration.seconds(1));
        
        // 3. Switch to another screen once the countdown is finished
<<<<<<< Updated upstream
        pause.setOnFinished(event -> navigationManager.switchTo("debug.fxml"));
=======
        pause.setOnFinished(event -> navigationManager.switchTo("manager_reference.fxml"));
>>>>>>> Stashed changes

        // 4. Start the countdown
        pause.play();
    }
}