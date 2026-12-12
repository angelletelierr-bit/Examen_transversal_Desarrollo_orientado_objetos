package cl.duoc.bicicletas;

import cl.duoc.bicicletas.controller.BicicletaController;
import cl.duoc.bicicletas.dao.BicicletaDAOSQLite;
import cl.duoc.bicicletas.dao.ConexionBD;
import cl.duoc.bicicletas.exception.PersistenciaException;
import cl.duoc.bicicletas.repository.BicicletaRepository;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

/** Clase de inicio JavaFX: prepara la BD, arma las capas y muestra la vista principal. */
public class App extends Application {

    private static final String VISTA = "/cl/duoc/bicicletas/view/bicicletas-view.fxml";
    private static final String ESTILOS = "/cl/duoc/bicicletas/view/estilos.css";

    @Override
    public void start(Stage stage) throws IOException {
        try {
            ConexionBD.inicializarEsquema();
        } catch (PersistenciaException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR, e.getMessage());
            alerta.setHeaderText("No se pudo conectar a la base de datos");
            alerta.showAndWait();
            Platform.exit();
            return;
        }

        // Armado de capas: DAO concreto -> Repository -> Controlador
        BicicletaRepository repository = new BicicletaRepository(new BicicletaDAOSQLite());

        FXMLLoader loader = new FXMLLoader(App.class.getResource(VISTA));
        loader.setControllerFactory(tipo -> new BicicletaController(repository));

        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(App.class.getResource(ESTILOS).toExternalForm());

        stage.setTitle("Inventario de bicicletas");
        stage.setScene(scene);
        stage.setMinWidth(950);
        stage.setMinHeight(560);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
