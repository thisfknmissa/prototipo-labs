module mx.edu.labs {
    requires transitive javafx.controls;
    requires transitive javafx.graphics;
    requires javafx.fxml;
    requires java.sql;

    exports application;
    exports application.Controlador;
    exports application.Modelo;
    exports application.Librerias;

    opens application to javafx.graphics;
    opens application.Controlador to javafx.fxml;
    opens application.Modelo to javafx.base;
}
