package com.servitec.express.servitecexpress.dao;

import com.servitec.express.servitecexpress.exception.PersistenciaException;
import com.servitec.express.servitecexpress.model.Equipo;
import java.util.List;

// Contrato DAO para Equipo (IE 2.7.1)
public interface EquipoDAO {
    List<Equipo> obtenerTodos() throws PersistenciaException;
    void insertar(Equipo equipo) throws PersistenciaException;
    void actualizar(Equipo equipo) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
