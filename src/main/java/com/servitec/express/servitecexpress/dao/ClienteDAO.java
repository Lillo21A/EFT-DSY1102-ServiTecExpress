package com.servitec.express.servitecexpress.dao;

import com.servitec.express.servitecexpress.exception.PersistenciaException;
import com.servitec.express.servitecexpress.model.Cliente;
import java.util.List;

// Contrato DAO para Cliente (IE 2.7.1)
public interface ClienteDAO {
    List<Cliente> obtenerTodos() throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;
}
