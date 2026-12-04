package com.servitec.express.servitecexpress.model;

import com.servitec.express.servitecexpress.exception.ValidacionException;

public class AllInOne extends Equipo {
    private String sistemaOperativo;   // Windows, Linux u otro
    private String tipoAlmacenamiento; // HDD o SSD

    public AllInOne(String codigo, String marca, String modelo, String descripcionProblema,
                    EstadoReparacion estado, Cliente cliente, String sistemaOperativo, String tipoAlmacenamiento)
            throws ValidacionException {
        super(codigo, marca, modelo, descripcionProblema, estado, cliente);
        setSistemaOperativo(sistemaOperativo);
        setTipoAlmacenamiento(tipoAlmacenamiento);
    }

    public String getSistemaOperativo() { return sistemaOperativo; }
    public void setSistemaOperativo(String sistemaOperativo) throws ValidacionException {
        if (sistemaOperativo == null || sistemaOperativo.trim().isEmpty()) {
            throw new ValidacionException("Seleccione el sistema operativo.");
        }
        this.sistemaOperativo = sistemaOperativo.trim();
    }

    public String getTipoAlmacenamiento() { return tipoAlmacenamiento; }
    public void setTipoAlmacenamiento(String tipoAlmacenamiento) throws ValidacionException {
        if (tipoAlmacenamiento == null || tipoAlmacenamiento.trim().isEmpty()) {
            throw new ValidacionException("Seleccione el tipo de almacenamiento (HDD o SSD).");
        }
        this.tipoAlmacenamiento = tipoAlmacenamiento.trim().toUpperCase();
    }

    // C2: Base $28.000 + $20.000 si el almacenamiento es SSD
    @Override
    public double calcularCostoEstimado() {
        double base = 28000.0;
        if ("SSD".equalsIgnoreCase(tipoAlmacenamiento)) {
            base += 20000.0;
        }
        return base;
    }

    @Override
    public String getTipoEquipo() { return "All-in-One"; }

    @Override
    public String getDetalleEspecifico() {
        return "SO: " + sistemaOperativo + " | Disco: " + tipoAlmacenamiento;
    }

    @Override
    public String realizarMantenimiento() {
        return "All-in-One " + getCodigo() + ": desmontaje de panel trasero, limpieza interna y cambio de pasta térmica (+$12.000).";
    }
}
