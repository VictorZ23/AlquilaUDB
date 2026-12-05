package com.alquilaudb.spring.servicio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AutenticacionSpringServiceTest {

    private static final String CLAVE_ADMIN = "AdminDePrueba-2026!";
    private static final String CLAVE_VISITANTE = "VisitanteDePrueba-2026!";

    private AutenticacionSpringService servicio;

    @BeforeEach
    void preparar() {
        servicio = new AutenticacionSpringService();
        servicio.iniciarConCredenciales(CLAVE_ADMIN, CLAVE_VISITANTE);
    }

    @Test
    void administradorPuedeAutenticarseVariasVecesSeguidas() {
        // Regresion: antes la primera autenticacion borraba el hash
        // almacenado en el User compartido y las siguientes daban 401.
        for (int intento = 0; intento < 4; intento++) {
            Authentication resultado = servicio.autenticar("admin", CLAVE_ADMIN);
            assertTrue(resultado.isAuthenticated());
            assertTrue(tieneRol(resultado, "ROLE_ADMIN"));
        }
    }

    @Test
    void visitantePuedeAutenticarseVariasVeces() {
        for (int intento = 0; intento < 3; intento++) {
            Authentication resultado = servicio.autenticar("visitante", CLAVE_VISITANTE);
            assertTrue(resultado.isAuthenticated());
            assertTrue(tieneRol(resultado, "ROLE_VISITANTE"));
            assertFalse(tieneRol(resultado, "ROLE_ADMIN"));
        }
    }

    @Test
    void usuariosPuedenAlternarAutenticaciones() {
        assertTrue(tieneRol(servicio.autenticar("admin", CLAVE_ADMIN), "ROLE_ADMIN"));
        assertTrue(tieneRol(servicio.autenticar("visitante", CLAVE_VISITANTE), "ROLE_VISITANTE"));
        assertTrue(tieneRol(servicio.autenticar("admin", CLAVE_ADMIN), "ROLE_ADMIN"));
    }

    @Test
    void contrasenaIncorrectaEsRechazadaSinBloquearAutenticacionesPosteriores() {
        assertThrows(AuthenticationException.class,
                () -> servicio.autenticar("admin", "ClaveIncorrecta123"));
        assertTrue(servicio.autenticar("admin", CLAVE_ADMIN).isAuthenticated());
    }

    @Test
    void usuarioDesconocidoEsRechazado() {
        assertThrows(AuthenticationException.class,
                () -> servicio.autenticar("desconocido", CLAVE_ADMIN));
    }

    @Test
    void faltaDeConfiguracionImpideAutenticarse() {
        servicio.iniciarConCredenciales(null, null);
        assertFalse(servicio.estaConfigurado());
        assertThrows(IllegalStateException.class,
                () -> servicio.autenticar("admin", CLAVE_ADMIN));
    }

    private boolean tieneRol(Authentication autenticacion, String rol) {
        return autenticacion.getAuthorities().stream()
                .anyMatch(autoridad -> rol.equals(autoridad.getAuthority()));
    }
}