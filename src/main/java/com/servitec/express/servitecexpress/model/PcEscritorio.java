package com.servitec.express.servitecexpress.model;

import com.servitec.express.servitecexpress.exception.ValidacionException;

public class PcEscritorio extends Equipo {
    private String tipoGabinete; // torre, mini o compacto
    private String tipoGpu;      // integrada o dedicada

    public PcEscritorio(String codigo, String marca, String modelo, String descripcionProblema,
                        EstadoReparacion estado, Cliente cliente, String tipoGabinete, String tipoGpu)
            throws ValidacionException {
        super(codigo, marca, modelo, descripcionProblema, estado, cliente);
        setTipoGabinete(tipoGabinete);
        setTipoGpu(tipoGpu);
    }

    public String getTipoGabinete() { return tipoGabinete; }
    public void setTipoGabinete(String tipoGabinete) throws ValidacionException {
        if (tipoGabinete == null || tipoGabinete.trim().isEmpty()) {
            throw new ValidacionException("Seleccione el tipo de gabinete.");
        }
        this.tipoGabinete = tipoGabinete.trim().toLowerCase();
    }

    public String getTipoGpu() { return tipoGpu; }
    public void setTipoGpu(String tipoGpu) throws ValidacionException {
        if (tipoGpu == null || tipoGpu.trim().isEmpty()) {
            throw new ValidacionException("Seleccione el tipo de tarjeta de video.");
        }
        this.tipoGpu = tipoGpu.trim().toLowerCase();
    }

    // C2: Base $25.000 + $30.000 si la tarjeta de video es dedicada
    @Override
    public double calcularCostoEstimado() {
        double base = 25000.0;
        if ("dedicada".equalsIgnoreCase(tipoGpu)) {
            base += 30000.0;
        }
        return base;
    }

    @Override
    public String getTipoEquipo() { return "PC de escritorio"; }

    @Override
    public String getDetalleEspecifico() {
        return "Gabinete: " + tipoGabinete + " | GPU: " + tipoGpu;
    }

    @Override
    public String realizarMantenimiento() {
        return "PC Escritorio " + getCodigo() + ": sopleteo de gabinete " + tipoGabinete + " y pasta térmica en CPU/GPU (+$12.000).";
    }
}