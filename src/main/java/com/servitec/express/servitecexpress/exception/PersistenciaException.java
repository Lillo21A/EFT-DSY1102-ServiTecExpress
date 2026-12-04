package com.servitec.express.servitecexpress.exception;

// Excepción específica para aislar fallos de SQL/JDBC de la capa visual (IE 1.5.1 / IE 3.3.1)
public class PersistenciaException extends Exception {
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
