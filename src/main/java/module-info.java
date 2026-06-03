module fr.flowly {
    requires transitive javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires org.kordamp.ikonli.javafx;
    
    requires com.gluonhq.maps;

    opens fr.flowly to javafx.fxml;
    exports fr.flowly;
}