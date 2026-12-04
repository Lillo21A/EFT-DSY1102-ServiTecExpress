package com.servitec.express.servitecexpress.model;

import com.servitec.express.servitecexpress.exception.ValidacionException;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Cliente(String rut, String nombreCompleto, String telefono, String correo) throws ValidacionException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() { return rut; }

    public void setRut(String rut) throws ValidacionException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new ValidacionException("El RUT del cliente es obligatorio.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() { return nombreCompleto; }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionException {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
            throw new ValidacionException("El nombre completo debe tener al menos 3 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() { return telefono; }

    public void setTelefono(String telefono) throws ValidacionException {
        // C4: Teléfono debe tener exactamente 9 dígitos numéricos
        if (telefono == null || !telefono.trim().matches("^[0-9]{9}$")) {
            throw new ValidacionException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() { return correo; }

    public void setCorreo(String correo) throws ValidacionException {
        if (correo == null || !correo.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidacionException("El correo electrónico ingresado no es válido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}
