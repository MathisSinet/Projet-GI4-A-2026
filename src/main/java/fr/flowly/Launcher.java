package fr.flowly;

import javafx.application.Application;

public class Launcher {
    public static void main(String[] args) {
        System.setProperty("sun.net.http.allowRestrictedHeaders", "true");
        
        Application.launch(FlowlyApp.class, args);
    }
}