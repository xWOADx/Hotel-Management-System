module com.hotel {

    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    requires java.sql;
    requires java.prefs;
    requires mysql.connector.j;

    requires atlantafx.base;

    requires org.kordamp.ikonli.core;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.materialdesign2;

    exports com.hotel.app to javafx.graphics;
}