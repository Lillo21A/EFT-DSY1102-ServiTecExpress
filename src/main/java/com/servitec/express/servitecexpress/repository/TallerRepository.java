package com.servitec.express.servitecexpress.repository;

import com.servitec.express.servitecexpress.dao.ClienteDAO;
import com.servitec.express.servitecexpress.dao.EquipoDAO;
import com.servitec.express.servitecexpress.exception.PersistenciaException;
import com.servitec.express.servitecexpress.model.Cliente;
import com.servitec.express.servitecexpress.model.Equipo;

import java.util.List;


public class TallerRepository {

    private final EquipoDAO equipoDAO;
    private final ClienteDAO clienteDAO;

    public TallerRepository(EquipoDAO equipoDAO, ClienteDAO clienteDAO) {
        this.equipoDAO = equipoDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<Equipo> listarEquipos() throws PersistenciaException {
        return equipoDAO.obtenerTodos();
    }

    public void registrarEquipo(Equipo equipo) throws PersistenciaException {
        equipoDAO.insertar(equipo);
    }

    public void actualizarEquipo(Equipo equipo) throws PersistenciaException {
        equipoDAO.actualizar(equipo);
    }

    public void eliminarEquipo(String codigo) throws PersistenciaException {
        equipoDAO.eliminar(codigo);
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDAO.obtenerTodos();
    }

    public void registrarCliente(Cliente cliente) throws PersistenciaException {
        clienteDAO.insertar(cliente);
    }
}
