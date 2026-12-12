package cl.duoc.bicicletas.controller;

import cl.duoc.bicicletas.exception.PersistenciaException;
import cl.duoc.bicicletas.exception.ValidacionException;
import cl.duoc.bicicletas.model.Bicicleta;
import cl.duoc.bicicletas.model.Convencional;
import cl.duoc.bicicletas.model.Electrica;
import cl.duoc.bicicletas.repository.BicicletaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

/**
 * Controlador de la vista única (bicicletas-view.fxml).
 * Recibe las acciones del usuario y se comunica SOLO con el Repository.
 */
public class BicicletaController {

    // ---------- Buscador ----------
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;

    // ---------- Tabla ----------
    @FXML private TableView<Bicicleta> tblBicicletas;
    @FXML private TableColumn<Bicicleta, String> colCodigo;
    @FXML private TableColumn<Bicicleta, String> colModelo;
    @FXML private TableColumn<Bicicleta, String> colTipo;
    @FXML private TableColumn<Bicicleta, String> colDetalle;
    @FXML private TableColumn<Bicicleta, String> colResultado;

    // ---------- Formulario ----------
    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtModelo;
    @FXML private DatePicker dpFechaIngreso;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private VBox panelConvencional;
    @FXML private TextField txtMarchas;
    @FXML private VBox panelElectrica;
    @FXML private TextField txtAutonomia;
    @FXML private Button btnEliminar;
    @FXML private Label lblMensaje;
    @FXML private HBox panelConfirmacion;
    @FXML private Label lblConfirmacion;
    @FXML private Label lblResumen;

    private final BicicletaRepository repository;
    private final ObservableList<Bicicleta> datosTabla = FXCollections.observableArrayList();

    /** Bicicleta seleccionada en la tabla; null cuando se está creando una nueva. */
    private Bicicleta seleccionada;

    public BicicletaController(BicicletaRepository repository) {
        this.repository = repository;
    }

    /** Lo llama JavaFX automáticamente después de inyectar los @FXML. */
    @FXML
    public void initialize() {
        configurarTabla();

        cmbTipo.getItems().setAll(Convencional.TIPO, Electrica.TIPO);
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> mostrarCamposDelTipo(nuevo));

        cmbFiltroTipo.getItems().setAll(BicicletaRepository.TODOS, Convencional.TIPO, Electrica.TIPO);
        cmbFiltroTipo.setValue(BicicletaRepository.TODOS);

        // Filtrado dinámico: se actualiza con cada tecla, sin presionar botones
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> refrescarTabla());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> refrescarTabla());

        // Seleccionar una fila carga sus datos en el formulario
        tblBicicletas.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, nueva) -> {
                    if (nueva != null) {
                        cargarEnFormulario(nueva);
                    }
                });

        try {
            repository.cargar();
        } catch (PersistenciaException e) {
            mostrarError("No se pudo cargar el inventario: " + e.getMessage());
        }
        limpiarFormulario();
        refrescarTabla();
    }

    // =====================================================================
    // Manejadores de eventos (vinculados en el FXML con onAction)
    // =====================================================================

    @FXML
    private void onNuevo(ActionEvent event) {
        tblBicicletas.getSelectionModel().clearSelection();
        limpiarFormulario();
        txtCodigo.requestFocus();
        mostrarInfo("Ingrese los datos de la nueva bicicleta");
    }

    @FXML
    private void onGuardar(ActionEvent event) {
        try {
            Bicicleta bicicleta = construirDesdeFormulario();
            boolean esNueva = bicicleta.getId() == 0;
            repository.guardar(bicicleta);
            refrescarTabla();
            limpiarFormulario();
            mostrarExito(esNueva ? "Bicicleta " + bicicleta.getCodigo() + " registrada"
                                 : "Bicicleta " + bicicleta.getCodigo() + " actualizada");
        } catch (NumberFormatException e) {
            mostrarError("Marchas y autonomía deben ser números enteros");
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar(ActionEvent event) {
        tblBicicletas.getSelectionModel().clearSelection();
        limpiarFormulario();
        mostrarInfo("Formulario limpio");
    }

    /** Eliminar no borra de inmediato: muestra la confirmación en la misma vista. */
    @FXML
    private void onEliminar(ActionEvent event) {
        if (seleccionada == null) {
            mostrarError("Seleccione una bicicleta de la tabla para eliminar");
            return;
        }
        lblConfirmacion.setText("¿Eliminar la bicicleta " + seleccionada.getCodigo() + "?");
        mostrarConfirmacion(true);
    }

    @FXML
    private void onConfirmarEliminar(ActionEvent event) {
        if (seleccionada == null) {
            mostrarConfirmacion(false);
            return;
        }
        String codigo = seleccionada.getCodigo();
        try {
            repository.eliminar(seleccionada);
            tblBicicletas.getSelectionModel().clearSelection();
            limpiarFormulario();
            refrescarTabla();
            mostrarExito("Bicicleta " + codigo + " eliminada");
        } catch (PersistenciaException e) {
            mostrarError("No se pudo eliminar: " + e.getMessage());
        } finally {
            mostrarConfirmacion(false);
        }
    }

    @FXML
    private void onCancelarEliminar(ActionEvent event) {
        mostrarConfirmacion(false);
        mostrarInfo("Eliminación cancelada");
    }

    // =====================================================================
    // Métodos auxiliares
    // =====================================================================

    private void configurarTabla() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colModelo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModelo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        // Polimorfismo: getResultado() muestra $2.000/h o $3.000/h según la subclase
        colResultado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getResultado()));
        tblBicicletas.setItems(datosTabla);
    }

    /** Vuelve a pedir al Repository la lista filtrada y la pone en la colección observable. */
    private void refrescarTabla() {
        datosTabla.setAll(repository.buscar(txtBuscar.getText(), cmbFiltroTipo.getValue()));
        lblResumen.setText(repository.resumen());
    }

    private void mostrarCamposDelTipo(String tipo) {
        boolean esConvencional = Convencional.TIPO.equals(tipo);
        boolean esElectrica = Electrica.TIPO.equals(tipo);
        panelConvencional.setVisible(esConvencional);
        panelConvencional.setManaged(esConvencional);
        panelElectrica.setVisible(esElectrica);
        panelElectrica.setManaged(esElectrica);
    }

    private void cargarEnFormulario(Bicicleta b) {
        seleccionada = b;
        lblTituloFormulario.setText("Editar bicicleta " + b.getCodigo());
        txtCodigo.setText(b.getCodigo());
        txtModelo.setText(b.getModelo());
        dpFechaIngreso.setValue(b.getFechaIngreso());
        cmbTipo.setValue(b.getTipo());
        txtMarchas.clear();
        txtAutonomia.clear();
        if (b instanceof Convencional c) {
            txtMarchas.setText(String.valueOf(c.getMarchas()));
        } else if (b instanceof Electrica e) {
            txtAutonomia.setText(String.valueOf(e.getAutonomiaKm()));
        }
        btnEliminar.setDisable(false);
        mostrarConfirmacion(false);
        lblMensaje.setText("");
    }

    private void limpiarFormulario() {
        seleccionada = null;
        lblTituloFormulario.setText("Nueva bicicleta");
        txtCodigo.clear();
        txtModelo.clear();
        dpFechaIngreso.setValue(LocalDate.now());
        cmbTipo.setValue(Convencional.TIPO);
        txtMarchas.clear();
        txtAutonomia.clear();
        btnEliminar.setDisable(true);
        mostrarConfirmacion(false);
    }

    /**
     * Lee el formulario y crea la subclase correspondiente.
     * Valida aquí lo que es propio de la vista (campos vacíos y formato numérico);
     * las reglas de negocio las valida el modelo con validar().
     */
    private Bicicleta construirDesdeFormulario() throws ValidacionException {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Seleccione el tipo de bicicleta");
        }
        if (dpFechaIngreso.getValue() == null) {
            throw new ValidacionException("Seleccione una fecha de ingreso válida");
        }
        long id = seleccionada == null ? 0 : seleccionada.getId();
        String codigo = txtCodigo.getText();
        String modelo = txtModelo.getText();
        LocalDate fecha = dpFechaIngreso.getValue();

        if (Convencional.TIPO.equals(tipo)) {
            int marchas = leerEntero(txtMarchas, "marchas");
            return new Convencional(id, codigo, modelo, fecha, marchas);
        } else {
            int autonomia = leerEntero(txtAutonomia, "autonomía (km)");
            return new Electrica(id, codigo, modelo, fecha, autonomia);
        }
    }

    private int leerEntero(TextField campo, String nombreCampo) throws ValidacionException {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            throw new ValidacionException("El campo " + nombreCampo + " es obligatorio");
        }
        return Integer.parseInt(texto); // puede lanzar NumberFormatException (se captura en onGuardar)
    }

    private void mostrarConfirmacion(boolean visible) {
        panelConfirmacion.setVisible(visible);
        panelConfirmacion.setManaged(visible);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-exito");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-error");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-info");
    }

    private void mostrarMensaje(String mensaje, String claseCss) {
        lblMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-error", "mensaje-info");
        lblMensaje.getStyleClass().add(claseCss);
        lblMensaje.setText(mensaje);
    }
}
