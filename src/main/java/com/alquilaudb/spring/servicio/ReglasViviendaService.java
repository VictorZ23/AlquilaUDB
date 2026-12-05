package com.alquilaudb.spring.servicio;

import org.springframework.stereotype.Service;

@Service
public class ReglasViviendaService {

    public boolean datosValidos(double precio, int habitaciones) {
        return Double.isFinite(precio)
                && precio > 0
                && habitaciones > 0;
    }
}