package com.servitec.express.servitecexpress.controller;

import com.servitec.express.servitecexpress.dao.ClienteDAOImpl;
import com.servitec.express.servitecexpress.dao.EquipoDAOImpl;
import com.servitec.express.servitecexpress.exception.PersistenciaException;
import com.servitec.express.servitecexpress.exception.ValidacionException;
import com.servitec.express.servitecexpress.model.*;
import com.servitec.express.servitecexpress.repository.TallerRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

public class MainController {
    @FXML private TextField txtBuscar;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<String> cmbTipoEquipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private ComboBox<EstadoReparacion> cmbEstado;
    @FXML private Label lblDato1;
    @FXML private ComboBox<String> cmbDato1;
    @FXML private Label lblDato2;
    @FXML private TextField txtHorasBateria;
    @FXML private ComboBox<String> cmbDato2;
    @FXML private TextArea txtProblema;
    @FXML private CheckBox chkMantenimiento;
    @FXML private Label lblCostoEstimado;
    @FXML private Label lblBarraEstado;

    @FXML private TableView<Equipo> tblEquipos;
    @FXML private TableColumn<Equipo, String> colCodigo;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colMarcaModelo;
    @FXML private TableColumn<Equipo, String> colCliente;
    @FXML private TableColumn<Equipo, String> colDetalle;
    @FXML private TableColumn<Equipo, String> colEstado;
    @FXML private TableColumn<Equipo, String> colCosto;

    // El controlador solo conoce el Repository, nunca directamente el DAO ni ConexionBD (IE 2.7.1)
    private final TallerRepository repository = new TallerRepository(new EquipoDAOImpl(), new ClienteDAOImpl());
    private final ObservableList<Equipo> listaEquipos = FXCollections.observableArrayList();
    private FilteredList<Equipo> listaFiltrada;
    private final NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    @FXML
    public void initialize() {
        configurarTabla();
        configurarFiltrosDinamicos();
        configurarFormularioDinamico();
        cargarDatosDesdeBD();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoEquipo()));
        colMarcaModelo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca() + " " + c.getValue().getModelo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombreCompleto()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalleEspecifico()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        // Invoca método polimórfico sobrecargado calcularCostoEstimado(boolean)
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(
                formatoCLP.format(c.getValue().calcularCostoEstimado(chkMantenimiento.isSelected()))
        ));

        tblEquipos.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                cargarEquipoEnFormulario(sel);
            }
        });
    }

    // Filtrado dinámico en tiempo real sin pulsar botón (IE 2.5.1)
    private void configurarFiltrosDinamicos() {
        listaFiltrada = new FilteredList<>(listaEquipos, p -> true);
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = (newVal == null) ? "" : newVal.trim().toLowerCase();
            listaFiltrada.setPredicate(eq -> {
                if (filtro.isEmpty()) return true;
                return eq.getCodigo().toLowerCase().contains(filtro)
                        || eq.getTipoEquipo().toLowerCase().contains(filtro)
                        || eq.getMarca().toLowerCase().contains(filtro)
                        || eq.getModelo().toLowerCase().contains(filtro)
                        || eq.getCliente().getNombreCompleto().toLowerCase().contains(filtro)
                        || eq.getCliente().getRut().toLowerCase().contains(filtro)
                        || eq.getEstado().getEtiqueta().toLowerCase().contains(filtro);
            });
        });
        tblEquipos.setItems(listaFiltrada);
    }

    private void configurarFormularioDinamico() {
        cmbTipoEquipo.setItems(FXCollections.observableArrayList("Notebook", "PC de escritorio", "All-in-One"));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoReparacion.values()));

        cmbTipoEquipo.valueProperty().addListener((obs, oldVal, nuevoTipo) -> actualizarCamposSegunTipo(nuevoTipo));
        cmbDato1.valueProperty().addListener((obs, o, n) -> recalcularVistaPreviaCosto());
        cmbDato2.valueProperty().addListener((obs, o, n) -> recalcularVistaPreviaCosto());
        chkMantenimiento.selectedProperty().addListener((obs, o, n) -> {
            recalcularVistaPreviaCosto();
            tblEquipos.refresh();
        });

        cmbTipoEquipo.setValue("Notebook");
        cmbEstado.setValue(EstadoReparacion.RECIBIDO);
    }

    private void actualizarCamposSegunTipo(String tipo) {
        if ("Notebook".equals(tipo)) {
            lblDato1.setText("Tipo Falla:");
            cmbDato1.setItems(FXCollections.observableArrayList("pantalla", "batería", "teclado", "otra"));
            cmbDato1.setValue("pantalla");

            lblDato2.setText("Horas Batería (2-15):");
            txtHorasBateria.setVisible(true);
            txtHorasBateria.setManaged(true);
            cmbDato2.setVisible(false);
            cmbDato2.setManaged(false);
        } else if ("PC de escritorio".equals(tipo)) {
            lblDato1.setText("Tipo Gabinete:");
            cmbDato1.setItems(FXCollections.observableArrayList("torre", "mini", "compacto"));
            cmbDato1.setValue("torre");

            lblDato2.setText("Tarjeta de Video:");
            txtHorasBateria.setVisible(false);
            txtHorasBateria.setManaged(false);
            cmbDato2.setVisible(true);
            cmbDato2.setManaged(true);
            cmbDato2.setItems(FXCollections.observableArrayList("integrada", "dedicada"));
            cmbDato2.setValue("integrada");
        } else if ("All-in-One".equals(tipo)) {
            lblDato1.setText("Sistema Operativo:");
            cmbDato1.setItems(FXCollections.observableArrayList("Windows", "Linux", "otro"));
            cmbDato1.setValue("Windows");

            lblDato2.setText("Almacenamiento:");
            txtHorasBateria.setVisible(false);
            txtHorasBateria.setManaged(false);
            cmbDato2.setVisible(true);
            cmbDato2.setManaged(true);
            cmbDato2.setItems(FXCollections.observableArrayList("HDD", "SSD"));
            cmbDato2.setValue("HDD");
        }
        recalcularVistaPreviaCosto();
    }

    private void recalcularVistaPreviaCosto() {
        String tipo = cmbTipoEquipo.getValue();
        double est = 0;
        if ("Notebook".equals(tipo)) {
            est = switch (String.valueOf(cmbDato1.getValue())) {
                case "pantalla" -> 90000;
                case "batería" -> 65000;
                case "teclado" -> 55000;
                default -> 45000;
            };
        } else if ("PC de escritorio".equals(tipo)) {
            est = "dedicada".equals(cmbDato2.getValue()) ? 55000 : 25000;
        } else if ("All-in-One".equals(tipo)) {
            est = "SSD".equals(cmbDato2.getValue()) ? 48000 : 28000;
        }
        if (chkMantenimiento.isSelected()) {
            est += Mantenible.COSTO_MANTENIMIENTO;
        }
        lblCostoEstimado.setText("Costo Estimado: " + formatoCLP.format(est));
    }

    private void cargarDatosDesdeBD() {
        try {
            cmbCliente.setItems(FXCollections.observableArrayList(repository.listarClientes()));
            listaEquipos.setAll(repository.listarEquipos());
            lblBarraEstado.setText("Conectado a MySQL. Equipos cargados: " + listaEquipos.size());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private Equipo construirEquipoDesdeFormulario() throws ValidacionException {
        String codigo = txtCodigo.getText();
        Cliente cliente = cmbCliente.getValue();
        String tipo = cmbTipoEquipo.getValue();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        String problema = txtProblema.getText();
        EstadoReparacion estado = cmbEstado.getValue();

        return switch (tipo) {
            case "Notebook" -> {
                int horas;
                try {
                    horas = Integer.parseInt(txtHorasBateria.getText().trim());
                } catch (NumberFormatException e) {
                    throw new ValidacionException("Las horas de batería deben ser un número entero entre 2 y 15.");
                }
                yield new Notebook(codigo, marca, modelo, problema, estado, cliente, cmbDato1.getValue(), horas);
            }
            case "PC de escritorio" ->
                    new PcEscritorio(codigo, marca, modelo, problema, estado, cliente, cmbDato1.getValue(), cmbDato2.getValue());
            case "All-in-One" ->
                    new AllInOne(codigo, marca, modelo, problema, estado, cliente, cmbDato1.getValue(), cmbDato2.getValue());
            default -> throw new ValidacionException("Seleccione un tipo de equipo válido.");
        };
    }

    @FXML
    private void guardarEquipo() {
        try {
            Equipo nuevo = construirEquipoDesdeFormulario();
            repository.registrarEquipo(nuevo);
            cargarDatosDesdeBD();
            limpiarFormulario();
            lblBarraEstado.setText("Equipo " + nuevo.getCodigo() + " registrado correctamente.");
        } catch (ValidacionException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Error al Registrar", e.getMessage());
        }
    }

    @FXML
    private void actualizarEquipo() {
        Equipo seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Selección requerida", "Seleccione un equipo de la tabla para actualizar.");
            return;
        }
        try {
            Equipo editado = construirEquipoDesdeFormulario();
            repository.actualizarEquipo(editado);
            cargarDatosDesdeBD();
            lblBarraEstado.setText("Equipo " + editado.getCodigo() + " actualizado.");
        } catch (ValidacionException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Error al Actualizar", e.getMessage());
        }
    }

    @FXML
    private void avanzarEstadoEquipo() {
        Equipo seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Selección requerida", "Seleccione un equipo para avanzar su estado.");
            return;
        }
        try {
            seleccionado.setEstado(seleccionado.getEstado().siguiente());
            repository.actualizarEquipo(seleccionado);
            cargarDatosDesdeBD();
            lblBarraEstado.setText("Estado actualizado a: " + seleccionado.getEstado().getEtiqueta());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Persistencia", e.getMessage());
        }
    }

    @FXML
    private void ejecutarMantenimiento() {
        Equipo seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Selección requerida", "Seleccione un equipo para aplicar mantenimiento.");
            return;
        }
        // Ejecución polimórfica de la interfaz Mantenible (IE 1.4.1 / IE 1.5.1)
        String resultado = seleccionado.realizarMantenimiento();
        mostrarAlerta(Alert.AlertType.INFORMATION, "Mantenimiento Preventivo (Interfaz Mantenible)", resultado);
    }

    @FXML
    private void eliminarEquipo() {
        Equipo seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Selección requerida", "Seleccione un equipo de la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarEquipo(seleccionado.getCodigo());
            cargarDatosDesdeBD();
            limpiarFormulario();
            lblBarraEstado.setText("Equipo " + seleccionado.getCodigo() + " eliminado.");
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar", e.getMessage());
        }
    }

    // Apertura de vista secundaria modal con transferencia de datos entre controladores (IE 2.6.1)
    @FXML
    private void abrirFormularioCliente() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/servitec/express/servitecexpress/cliente-form-view.fxml"));
            Scene scene = new Scene(loader.load());

            ClienteFormController formController = loader.getController();
            formController.setRepository(repository);

            Stage modal = new Stage();
            modal.setTitle("Nuevo Cliente — ServiTec Express");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setScene(scene);
            modal.showAndWait();

            // Recupera el cliente creado en la ventana secundaria y lo selecciona automáticamente
            Cliente creado = formController.getClienteCreado();
            if (creado != null) {
                cmbCliente.setItems(FXCollections.observableArrayList(repository.listarClientes()));
                cmbCliente.getSelectionModel().select(
                        cmbCliente.getItems().stream()
                                .filter(c -> c.getRut().equals(creado.getRut()))
                                .findFirst().orElse(null)
                );
                lblBarraEstado.setText("Cliente " + creado.getNombreCompleto() + " agregado y seleccionado.");
            }
        } catch (IOException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Ventana", "No se pudo abrir el formulario de cliente: " + e.getMessage());
        }
    }

    private void cargarEquipoEnFormulario(Equipo eq) {
        txtCodigo.setText(eq.getCodigo());
        txtCodigo.setDisable(true); // C5: El código no es modificable una vez registrado
        cmbTipoEquipo.setValue(eq.getTipoEquipo());
        cmbTipoEquipo.setDisable(true);
        txtMarca.setText(eq.getMarca());
        txtModelo.setText(eq.getModelo());
        txtProblema.setText(eq.getDescripcionProblema());
        cmbEstado.setValue(eq.getEstado());

        cmbCliente.getSelectionModel().select(
                cmbCliente.getItems().stream()
                        .filter(c -> c.getRut().equals(eq.getCliente().getRut()))
                        .findFirst().orElse(null)
        );

        if (eq instanceof Notebook nb) {
            cmbDato1.setValue(nb.getTipoFalla());
            txtHorasBateria.setText(String.valueOf(nb.getHorasBateria()));
        } else if (eq instanceof PcEscritorio pc) {
            cmbDato1.setValue(pc.getTipoGabinete());
            cmbDato2.setValue(pc.getTipoGpu());
        } else if (eq instanceof AllInOne aio) {
            cmbDato1.setValue(aio.getSistemaOperativo());
            cmbDato2.setValue(aio.getTipoAlmacenamiento());
        }
        lblCostoEstimado.setText("Costo Estimado: " + formatoCLP.format(eq.calcularCostoEstimado(chkMantenimiento.isSelected())));
    }

    @FXML
    private void limpiarFormulario() {
        tblEquipos.getSelectionModel().clearSelection();
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        cmbTipoEquipo.setDisable(false);
        cmbTipoEquipo.setValue("Notebook");
        txtMarca.clear();
        txtModelo.clear();
        txtHorasBateria.clear();
        txtProblema.clear();
        cmbEstado.setValue(EstadoReparacion.RECIBIDO);
        recalcularVistaPreviaCosto();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
