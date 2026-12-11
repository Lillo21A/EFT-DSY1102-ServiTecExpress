package com.servitec.express.servitecexpress.model;

import com.servitec.express.servitecexpress.exception.ValidacionException;

public class Notebook extends Equipo {
    private String tipoFalla;
    private int horasBateria;

    public Notebook(String codigo, String marca, String modelo, String descripcionProblema,
                    EstadoReparacion estado, Cliente cliente, String tipoFalla, int horasBateria)
            throws ValidacionException {
        super(codigo, marca, modelo, descripcionProblema, estado, cliente);
        setTipoFalla(tipoFalla);
        setHorasBateria(horasBateria);
    }

    public String getTipoFalla() { return tipoFalla; }
    public void setTipoFalla(String tipoFalla) throws ValidacionException {
        if (tipoFalla == null || tipoFalla.trim().isEmpty()) {
            throw new ValidacionException("Seleccione un tipo de falla para el Notebook.");
        }
        this.tipoFalla = tipoFalla.trim().toLowerCase();
    }

    public int getHorasBateria() { return horasBateria; }
    public void setHorasBateria(int horasBateria) throws ValidacionException {
        if (horasBateria < 2 || horasBateria > 15) {
            throw new ValidacionException("Las horas de batería deben estar entre 2 y 15.");
        }
        this.horasBateria = horasBateria;
    }


    @Override
    public double calcularCostoEstimado() {
        double base = 30000.0;
        return switch (tipoFalla) {
            case "pantalla" -> base + 60000.0;
            case "batería", "bateria" -> base + 35000.0;
            case "teclado" -> base + 25000.0;
            default -> base + 15000.0; // otra
        };
    }

    @Override
    public String getTipoEquipo() { return "Notebook"; }

    @Override
    public String getDetalleEspecifico() {
        return "Falla: " + tipoFalla + " | Batería: " + horasBateria + "h";
    }

    @Override
    public String realizarMantenimiento() {
        return "Notebook " + getCodigo() + ": limpieza de disipador compacto y cambio de pasta térmica realizados (+$12.000).";
    }
}
