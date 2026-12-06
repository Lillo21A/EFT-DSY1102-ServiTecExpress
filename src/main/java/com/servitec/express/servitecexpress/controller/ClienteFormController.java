package com.servitec.express.servitecexpress.controller;

import com.servitec.express.servitecexpress.exception.PersistenciaException;
import com.servitec.express.servitecexpress.exception.ValidacionException;
import com.servitec.express.servitecexpress.model.Cliente;
import com.servitec.express.servitecexpress.repository.TallerRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ClienteFormController {
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;

    private TallerRepository repository;
    private Cliente clienteCreado; // Se transfiere al controlador principal al cerrar (IE 2.6.1)

    public void setRepository(TallerRepository repository) {
        this.repository = repository;
    }

    public Cliente getClienteCreado() {
        return clienteCreado;
    }

    @FXML
    private void guardarCliente() {
        try {
            Cliente nuevo = new Cliente(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtCorreo.getText()
            );
            repository.registrarCliente(nuevo);
            this.clienteCreado = nuevo;
            cerrarVentana();
        } catch (ValidacionException | PersistenciaException e) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Validación de Cliente");
            alert.setHeaderText("No se pudo registrar el cliente");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void cancelar() {
        this.clienteCreado = null;
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtRut.getScene().getWindow();
        stage.close();
    }
}
