package com.servitec.express.servitecexpress.dao;

import com.servitec.express.servitecexpress.exception.PersistenciaException;
import com.servitec.express.servitecexpress.exception.ValidacionException;
import com.servitec.express.servitecexpress.model.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM cliente ORDER BY nombre_completo";

        // try-with-resources garantiza el cierre automático de Connection, PreparedStatement y ResultSet
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error SQL al consultar clientes: " + e.getMessage(), e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("Datos corruptos en la tabla cliente: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Asignación parametrizada para prevenir inyección SQL (IE 3.3.1)
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());

            // Verificación obligatoria de filas afectadas (IE 3.3.1)
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new PersistenciaException("No se pudo insertar el cliente en la base de datos.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Ya existe un cliente registrado con el RUT " + cliente.getRut(), e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error SQL al registrar cliente: " + e.getMessage(), e);
        }
    }
}
