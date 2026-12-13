module org.example.pescafisch.pescafisch {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires java.sql;

    opens org.example.pescafisch.pescafisch to javafx.fxml;
    opens org.example.pescafisch.pescafisch.Controller to javafx.fxml;
    opens org.example.pescafisch.pescafisch.model to javafx.base;
    exports org.example.pescafisch.pescafisch;
}