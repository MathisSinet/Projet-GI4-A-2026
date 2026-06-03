module fr.flowly {
    requires transitive javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.ikonli.javafx;

    opens fr.flowly to javafx.fxml;
    exports fr.flowly;
    
    requires com.google.gson;
	requires spring.security.crypto;
    opens fr.flowly.user to com.google.gson;
}