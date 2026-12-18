package cl.duoc.maquinaria.controller;

import cl.duoc.maquinaria.dao.ClienteDAO;
import cl.duoc.maquinaria.dao.ClienteMysqlDAO;
import cl.duoc.maquinaria.dao.EquipoDAO;
import cl.duoc.maquinaria.dao.EquipoMysqlDAO;
import cl.duoc.maquinaria.dao.PersistenciaException;
import cl.duoc.maquinaria.model.Cliente;
import cl.duoc.maquinaria.model.Equipo;
import cl.duoc.maquinaria.model.EstadoReparacion;
import cl.duoc.maquinaria.model.Notebook;
import cl.duoc.maquinaria.model.PCEscritorio;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ReparacionFormController {
    private final EquipoDAO equipoDAO = new EquipoMysqlDAO();
    private final ClienteDAO clienteDAO = new ClienteMysqlDAO();
    private Equipo equipoOriginal;

    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<EstadoReparacion> cbEstado;
    @FXML private ComboBox<String> cbEstadoBateria;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtDescripcionFalla;
    @FXML private TextField txtPulgadasPantalla;
    @FXML private TextField txtPotenciaFuente;
    @FXML private TextField txtTipoGabinete;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;
    @FXML private TextField txtCorreoCliente;

    @FXML private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Notebook.TIPO, PCEscritorio.TIPO));
        cbEstado.setItems(FXCollections.observableArrayList(EstadoReparacion.values()));
        cbEstadoBateria.setItems(FXCollections.observableArrayList("Buena", "Regular", "Mala"));
        cbTipo.valueProperty().addListener((obs, oldValue, value) -> actualizarCamposPorTipo());
        cbCliente.setItems(FXCollections.observableArrayList());
        try {
            cbCliente.getItems().setAll(clienteDAO.obtenerTodos());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
        limpiarDatosNuevo();
    }

    public void configurar(Equipo equipo) {
        if (equipo == null) return;
        equipoOriginal = equipo;
        cbTipo.setValue(equipo.getTipo());
        cbTipo.setDisable(true);
        cbEstado.setDisable(false);
        cbEstado.setValue(equipo.getEstado());
        txtMarca.setText(equipo.getMarca());
        txtModelo.setText(equipo.getModelo());
        txtDescripcionFalla.setText(equipo.getDescripcionFalla());
        cbCliente.getSelectionModel().select(equipo.getCliente());
        if (equipo instanceof Notebook notebook) {
            txtPulgadasPantalla.setText(String.valueOf(notebook.getPulgadasPantalla()));
            cbEstadoBateria.setValue(notebook.getEstadoBateria());
        } else if (equipo instanceof PCEscritorio pc) {
            txtPotenciaFuente.setText(String.valueOf(pc.getPotenciaFuente()));
            txtTipoGabinete.setText(pc.getTipoGabinete());
        }
        actualizarCamposPorTipo();
        txtTipoGabinete.setDisable(!(equipo instanceof PCEscritorio));
        txtPulgadasPantalla.setDisable(!(equipo instanceof Notebook));
        cbEstadoBateria.setDisable(!(equipo instanceof Notebook));
    }

    @FXML private void onGuardar() {
        try {
            Cliente cliente = crearClienteSeleccionado();
            Equipo equipo = crearEquipo(cliente);
            if (equipoOriginal == null) {
                equipoDAO.insertar(equipo);
            } else {
                equipo.setId(equipoOriginal.getId());
                equipo.setCodigo(equipoOriginal.getCodigo());
                equipoDAO.actualizar(equipo);
            }
            cerrar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML private void onCancelar() { cerrar(); }

    private Cliente crearClienteSeleccionado() {
        String nombre = txtNombreCliente.getText();
        if (nombre != null && !nombre.isBlank()) {
            return new Cliente(0, nombre, txtTelefonoCliente.getText(), txtCorreoCliente.getText());
        }
        Cliente cliente = cbCliente.getValue();
        if (cliente == null) throw new IllegalArgumentException("Selecciona un cliente existente o ingresa el nombre de uno nuevo.");
        return cliente;
    }

    private Equipo crearEquipo(Cliente cliente) {
        String tipo = cbTipo.getValue();
        if (tipo == null) throw new IllegalArgumentException("Selecciona el tipo de equipo.");
        if (cbEstado.getValue() == null) throw new IllegalArgumentException("Selecciona el estado de la reparación.");
        Equipo equipo;
        if (Notebook.TIPO.equals(tipo)) {
            if (cbEstadoBateria.getValue() == null) throw new IllegalArgumentException("Selecciona el estado de la batería.");
            equipo = new Notebook(txtMarca.getText(), txtModelo.getText(), txtDescripcionFalla.getText(),
                    cbEstado.getValue(), leerDecimal(txtPulgadasPantalla.getText()), cbEstadoBateria.getValue());
        } else {
            equipo = new PCEscritorio(txtMarca.getText(), txtModelo.getText(), txtDescripcionFalla.getText(),
                    cbEstado.getValue(), leerEntero(txtPotenciaFuente.getText()), txtTipoGabinete.getText());
        }
        equipo.setCliente(cliente);
        return equipo;
    }

    private int leerEntero(String texto) {
        try { return Integer.parseInt(texto.trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("La potencia debe ser un número entero."); }
    }

    private double leerDecimal(String texto) {
        try { return Double.parseDouble(texto.trim().replace(',', '.')); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("El tamaño de pantalla debe ser un número."); }
    }

    private void limpiarDatosNuevo() {
        cbEstado.setValue(EstadoReparacion.RECIBIDO);
        cbEstado.setDisable(true);
        actualizarCamposPorTipo();
    }

    private void actualizarCamposPorTipo() {
        boolean notebook = Notebook.TIPO.equals(cbTipo.getValue());
        boolean pc = PCEscritorio.TIPO.equals(cbTipo.getValue());
        txtPulgadasPantalla.setDisable(!notebook);
        cbEstadoBateria.setDisable(!notebook);
        txtPotenciaFuente.setDisable(!pc);
        txtTipoGabinete.setDisable(!pc);
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }

    private void cerrar() { ((Stage) cbTipo.getScene().getWindow()).close(); }
}
