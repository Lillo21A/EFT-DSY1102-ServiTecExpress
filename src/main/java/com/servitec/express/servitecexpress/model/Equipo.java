package com.servitec.express.servitecexpress.model;

import com.servitec.express.servitecexpress.exception.ValidacionException;

// Clase abstracta: no se puede instanciar directamente, obliga a usar sus subclases (IE 1.4.1)
public abstract class Equipo implements Mantenible {
    // C5: Identificador único y 'final' para que no pueda modificarse una vez registrado
    private final String codigo;
    private String marca;
    private String modelo;
    private String descripcionProblema;
    private EstadoReparacion estado;
    // Colaboración entre objetos: cada Equipo pertenece a un Cliente (IE 1.3.1)
    private Cliente cliente;

    protected Equipo(String codigo, String marca, String modelo, String descripcionProblema,
                     EstadoReparacion estado, Cliente cliente) throws ValidacionException {
        // C5: Validación de formato 3 letras mayúsculas + 4 dígitos (ej. ABC1234)
        if (codigo == null || !codigo.trim().toUpperCase().matches("^[A-Z]{3}[0-9]{4}$")) {
            throw new ValidacionException("El código debe tener 3 letras y 4 dígitos (ej. ABC1234).");
        }
        this.codigo = codigo.trim().toUpperCase();
        setMarca(marca);
        setModelo(modelo);
        setDescripcionProblema(descripcionProblema);
        this.estado = (estado != null) ? estado : EstadoReparacion.RECIBIDO;
        setCliente(cliente);
    }

    // Método abstracto polimórfico: cada subtipo calcula su presupuesto según sus reglas (C2 / IE 1.5.1)
    public abstract double calcularCostoEstimado();

    // Sobrecarga de método (IE 1.2.1): permite calcular el presupuesto sumando mantenimiento preventivo
    public double calcularCostoEstimado(boolean incluirMantenimiento) {
        double total = calcularCostoEstimado();
        if (incluirMantenimiento) {
            total += COSTO_MANTENIMIENTO;
        }
        return total;
    }

    public abstract String getTipoEquipo();
    public abstract String getDetalleEspecifico();

    // No existe setCodigo() para garantizar inmutabilidad tras el registro (C5)
    public String getCodigo() { return codigo; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) throws ValidacionException {
        if (marca == null || marca.trim().isEmpty()) {
            throw new ValidacionException("La marca del equipo es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) throws ValidacionException {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new ValidacionException("El modelo del equipo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public String getDescripcionProblema() { return descripcionProblema; }
    public void setDescripcionProblema(String descripcionProblema) throws ValidacionException {
        if (descripcionProblema == null || descripcionProblema.trim().isEmpty()) {
            throw new ValidacionException("Debe ingresar la descripción del problema.");
        }
        this.descripcionProblema = descripcionProblema.trim();
    }

    public EstadoReparacion getEstado() { return estado; }
    public void setEstado(EstadoReparacion estado) {
        if (estado != null) {
            this.estado = estado;
        }
    }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("Debe asociar un cliente al equipo.");
        }
        this.cliente = cliente;
    }
}