module u4.tapproyecto2026 {
    requires java.sql;
    requires javafx.controls;
    requires javafx.fxml;

    requires kernel;
    requires layout;
    requires io;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;

    opens u4.tapproyecto2026 to javafx.fxml;
    exports u4.tapproyecto2026;
    exports u4.tapproyecto2026.model;
    opens u4.tapproyecto2026.model to javafx.fxml;
}