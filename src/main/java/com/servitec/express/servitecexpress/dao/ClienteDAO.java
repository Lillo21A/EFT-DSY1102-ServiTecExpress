package com.servitec.express.servitecexpress.dao;

import com.servitec.express.servitecexpress.exception.PersistenciaException;
import com.servitec.express.servitecexpress.model.Cliente;
import java.util.List;


public interface ClienteDAO {
    List<Cliente> obtenerTodos() throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;
}
