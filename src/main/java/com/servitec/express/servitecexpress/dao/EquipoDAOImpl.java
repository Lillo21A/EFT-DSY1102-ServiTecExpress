package com.servitec.express.servitecexpress.dao;

import com.servitec.express.servitecexpress.exception.PersistenciaException;
import com.servitec.express.servitecexpress.exception.ValidacionException;
import com.servitec.express.servitecexpress.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipoDAOImpl implements EquipoDAO {

    @Override
    public List<Equipo> obtenerTodos() throws PersistenciaException {
        List<Equipo> equipos = new ArrayList<>();
        // JOIN para reconstruir tanto el Equipo como su Cliente asociado en una consulta
        String sql = "SELECT e.*, c.nombre_completo, c.telefono, c.correo\n" +
                     "FROM equipo e\n" +
                     "INNER JOIN cliente c ON e.rut_cliente = c.rut\n" +
                     "ORDER BY e.codigo\n";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut_cliente"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                );

                String codigo = rs.getString("codigo");
                String tipo = rs.getString("tipo_equipo");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                String problema = rs.getString("descripcion_problema");
                EstadoReparacion estado = EstadoReparacion.desdeTexto(rs.getString("estado"));

                // Instanciación polimórfica según discriminador tipo_equipo de la BD
                Equipo eq = switch (tipo) {
                    case "Notebook" -> new Notebook(
                            codigo, marca, modelo, problema, estado, cliente,
                            rs.getString("tipo_falla"),
                            rs.getInt("horas_bateria")
                    );
                    case "PC de escritorio" -> new PcEscritorio(
                            codigo, marca, modelo, problema, estado, cliente,
                            rs.getString("tipo_gabinete"),
                            rs.getString("tipo_gpu")
                    );
                    case "All-in-One" -> new AllInOne(
                            codigo, marca, modelo, problema, estado, cliente,
                            rs.getString("sistema_operativo"),
                            rs.getString("tipo_almacenamiento")
                    );
                    default -> throw new PersistenciaException("Tipo de equipo desconocido en BD: " + tipo);
                };
                equipos.add(eq);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error SQL al obtener equipos: " + e.getMessage(), e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("Error de integridad al reconstruir objeto: " + e.getMessage(), e);
        }
        return equipos;
    }

    @Override
    public void insertar(Equipo equipo) throws PersistenciaException {
        String sql = "INSERT INTO equipo (codigo, tipo_equipo, marca, modelo, descripcion_problema, estado,\n" +
                     "                    tipo_falla, horas_bateria, tipo_gabinete, tipo_gpu,\n" +
                     "                    sistema_operativo, tipo_almacenamiento, rut_cliente)\n" +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)\n";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, equipo.getCodigo());
            ps.setString(2, equipo.getTipoEquipo());
            ps.setString(3, equipo.getMarca());
            ps.setString(4, equipo.getModelo());
            ps.setString(5, equipo.getDescripcionProblema());
            ps.setString(6, equipo.getEstado().getEtiqueta());

            // Limpia columna específica antes de asignar según subclase (patrón Single Table Inheritance)
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.VARCHAR);

            if (equipo instanceof Notebook nb) {
                ps.setString(7, nb.getTipoFalla());
                ps.setInt(8, nb.getHorasBateria());
            } else if (equipo instanceof PcEscritorio pc) {
                ps.setString(9, pc.getTipoGabinete());
                ps.setString(10, pc.getTipoGpu());
            } else if (equipo instanceof AllInOne aio) {
                ps.setString(11, aio.getSistemaOperativo());
                ps.setString(12, aio.getTipoAlmacenamiento());
            }

            ps.setString(13, equipo.getCliente().getRut());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se insertó ningún registro en la tabla equipo.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("El código " + equipo.getCodigo() + " ya existe o el cliente no es válido.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error SQL al insertar equipo: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Equipo equipo) throws PersistenciaException {
        // El código (PK) no se modifica (C5); se actualizan datos editables y estado
        String sql = "UPDATE equipo\n" +
                     "SET marca = ?, modelo = ?, descripcion_problema = ?, estado = ?,\n" +
                     "    tipo_falla = ?, horas_bateria = ?, tipo_gabinete = ?, tipo_gpu = ?,\n" +
                     "    sistema_operativo = ?, tipo_almacenamiento = ?, rut_cliente = ?\n" +
                     "WHERE codigo = ?\n";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, equipo.getMarca());
            ps.setString(2, equipo.getModelo());
            ps.setString(3, equipo.getDescripcionProblema());
            ps.setString(4, equipo.getEstado().getEtiqueta());

            ps.setNull(5, Types.VARCHAR);
            ps.setNull(6, Types.INTEGER);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);

            if (equipo instanceof Notebook nb) {
                ps.setString(5, nb.getTipoFalla());
                ps.setInt(6, nb.getHorasBateria());
            } else if (equipo instanceof PcEscritorio pc) {
                ps.setString(7, pc.getTipoGabinete());
                ps.setString(8, pc.getTipoGpu());
            } else if (equipo instanceof AllInOne aio) {
                ps.setString(9, aio.getSistemaOperativo());
                ps.setString(10, aio.getTipoAlmacenamiento());
            }

            ps.setString(11, equipo.getCliente().getRut());
            ps.setString(12, equipo.getCodigo());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el equipo " + equipo.getCodigo() + " para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error SQL al actualizar equipo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM equipo WHERE codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el equipo " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error SQL al eliminar equipo: " + e.getMessage(), e);
        }
    }
}