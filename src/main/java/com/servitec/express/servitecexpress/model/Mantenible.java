package com.servitec.express.servitecexpress.model;

// Contrato de comportamiento común para equipos que reciben limpieza y pasta térmica (IE 1.4.1)
public interface Mantenible {
    double COSTO_MANTENIMIENTO = 12000.0;

    String realizarMantenimiento();
}
