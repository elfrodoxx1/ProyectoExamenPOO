package cl.duoc.maquinaria.controller;

import cl.duoc.maquinaria.dao.EquipoDAO;
import cl.duoc.maquinaria.dao.EquipoMysqlDAO;
import cl.duoc.maquinaria.dao.PersistenciaException;
import cl.duoc.maquinaria.model.Diagnosticable;
import cl.duoc.maquinaria.model.Equipo;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Locale;

public class MainController {
    private final EquipoDAO dao = new EquipoMysqlDAO();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtBuscar;
    @FXML private TableView<Equipo> tablaReparaciones;
    @FXML private TableColumn<Equipo, Integer> colId;
    @FXML private TableColumn<Equipo, String> colCodigo;
    @FXML private TableColumn<Equipo, String> colCliente;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colEstado;
    @FXML private TableColumn<Equipo, String> colCosto;
    @FXML private Label lblCantidad;
    @FXML private Label lblCostoTotal;
    @FXML private Label lblMensaje;

    private final ObservableList<Equipo> reparaciones = FXCollections.observableArrayList();
    private FilteredList<Equipo> reparacionesFiltradas;

    @FXML private void initialize() {
        reparacionesFiltradas = new FilteredList<>(reparaciones, equipo -> true);
        tablaReparaciones.setItems(reparacionesFiltradas);
        txtBuscar.textProperty().addListener((obs, oldValue, value) -> filtrar(value));
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(formatearCosto(c.getValue().calcularCosto())));
        tablaReparaciones.setPlaceholder(new Label("No hay reparaciones para mostrar."));
        tablaReparaciones.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada instanceof Diagnosticable diagnosticable) {
                mostrar(diagnosticable.generarDiagnostico(), "mensaje-info");
            }
        });
        cargarReparaciones();
    }

    @FXML private void onNuevo() { abrirFormulario(null); }

    @FXML private void onEditar() {
        Equipo seleccionada = tablaReparaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrar("Selecciona una reparación de la tabla para editar.", "mensaje-error");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML private void onEliminar() {
        Equipo seleccionada = tablaReparaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrar("Selecciona una reparación de la tabla para eliminar.", "mensaje-error");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        try {
            dao.eliminar(seleccionada.getId());
            cargarReparaciones();
            mostrar("Reparación eliminada correctamente.", "mensaje-exito");
        } catch (PersistenciaException e) {
            mostrar(e.getMessage(), "mensaje-error");
        }
    }

    private void abrirFormulario(Equipo equipo) {
        try {
            FXMLLoader loader = new FXMLLoader(MainController.class.getResource(
                    "/cl/duoc/maquinaria/view/reparacion-form.fxml"));
            Scene scene = new Scene(loader.load());
            ReparacionFormController controller = loader.getController();
            controller.configurar(equipo);
            Stage ventana = new Stage();
            ventana.setTitle(equipo == null ? "Nueva reparación" : "Editar reparación");
            ventana.initOwner(tablaReparaciones.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(scene);
            ventana.showAndWait();
            cargarReparaciones();
        } catch (IOException e) {
            mostrar("No se pudo abrir el formulario: " + e.getMessage(), "mensaje-error");
        }
    }

    private void cargarReparaciones() {
        try {
            reparaciones.setAll(dao.obtenerTodos());
            filtrar(txtBuscar.getText());
            lblCantidad.setText("Registros: " + reparaciones.size());
            double total = reparaciones.stream().mapToDouble(Equipo::calcularCosto).sum();
            lblCostoTotal.setText("Suma de presupuestos: " + formatearCosto(total));
        } catch (PersistenciaException e) {
            reparaciones.clear();
            lblCantidad.setText("Registros: 0");
            lblCostoTotal.setText("Suma de presupuestos: $0");
            mostrar(e.getMessage(), "mensaje-error");
        }
    }

    private void filtrar(String texto) {
        String criterio = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        reparacionesFiltradas.setPredicate(e -> criterio.isEmpty()
                || e.getCodigo().toLowerCase(Locale.ROOT).contains(criterio)
                || e.getMarca().toLowerCase(Locale.ROOT).contains(criterio)
                || e.getModelo().toLowerCase(Locale.ROOT).contains(criterio)
                || e.getCliente().getNombre().toLowerCase(Locale.ROOT).contains(criterio));
    }

    private String formatearCosto(double costo) { return String.format(LOCALE_CL, "$%,.0f", costo); }

    private void mostrar(String texto, String estilo) {
        lblMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-info", "mensaje-error");
        lblMensaje.getStyleClass().add(estilo);
        lblMensaje.setText(texto);
    }
}
