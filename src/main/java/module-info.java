module fr.flowly {
    // JavaFX dependencies
    requires transitive javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires org.controlsfx.controls;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.fontawesome5;
    requires transitive com.gluonhq.maps;
    opens fr.flowly to javafx.fxml;
    opens fr.flowly.viewcontroller to javafx.fxml;

    // User Database dependencies
    requires com.google.gson;
	requires spring.security.crypto;
    opens fr.flowly.user to com.google.gson;

    // Exports
    exports fr.flowly;
    exports fr.flowly.core;
    exports fr.flowly.user;
    exports fr.flowly.geometry;
}