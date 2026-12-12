module cl.duoc.bicicletas {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    // FXMLLoader necesita acceso por reflexión al controlador (@FXML)
    opens cl.duoc.bicicletas.controller to javafx.fxml;

    // JavaFX necesita poder instanciar la clase App
    exports cl.duoc.bicicletas;
}
