package com.servitec.express.servitecexpress.exception;

// Excepción personalizada para reglas de negocio y validación de formularios (IE 1.5.1)
public class ValidacionException extends Exception {
    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}