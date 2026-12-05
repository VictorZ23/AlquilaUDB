package com.alquilaudb.spring.servicio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias de las reglas de precio y habitaciones.
 * No necesitan Tomcat, una base de datos ni contrasenas.
 */
class ReglasViviendaServiceTest {

    private ReglasViviendaService servicio;

    @BeforeEach
    void preparar() {
        servicio = new ReglasViviendaService();
    }

    @Test
    void aceptaPrecioEnteroYHabitacionesValidas() {
        assertTrue(servicio.datosValidos(250.0, 2));
    }

    @Test
    void aceptaPrecioDecimalPositivo() {
        assertTrue(servicio.datosValidos(350.04, 6));
    }

    @Test
    void aceptaPrecioPositivoMuyPequeno() {
        assertTrue(servicio.datosValidos(Double.MIN_VALUE, 1));
    }

    @Test
    void aceptaPrecioPositivoMuyGrande() {
        assertTrue(servicio.datosValidos(Double.MAX_VALUE, 1));
    }

    @Test
    void rechazaPrecioCero() {
        assertFalse(servicio.datosValidos(0.0, 2));
    }

    @Test
    void rechazaPrecioCeroNegativo() {
        assertFalse(servicio.datosValidos(-0.0, 2));
    }

    @Test
    void rechazaPrecioNegativo() {
        assertFalse(servicio.datosValidos(-100.0, 2));
    }

    @Test
    void rechazaPrecioNoNumerico() {
        assertFalse(servicio.datosValidos(Double.NaN, 2));
    }

    @Test
    void rechazaInfinitoPositivo() {
        assertFalse(servicio.datosValidos(Double.POSITIVE_INFINITY, 2));
    }

    @Test
    void rechazaInfinitoNegativo() {
        assertFalse(servicio.datosValidos(Double.NEGATIVE_INFINITY, 2));
    }

    @Test
    void rechazaCeroHabitaciones() {
        assertFalse(servicio.datosValidos(250.0, 0));
    }

    @Test
    void rechazaHabitacionesNegativas() {
        assertFalse(servicio.datosValidos(250.0, -2));
    }

    @Test
    void aceptaCantidadAltaDeHabitaciones() {
        assertTrue(servicio.datosValidos(250.0, 100));
    }
}