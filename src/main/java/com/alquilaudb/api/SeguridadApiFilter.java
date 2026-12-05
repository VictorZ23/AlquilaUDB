package com.alquilaudb.api;

import com.alquilaudb.spring.SpringInicioListener;
import com.alquilaudb.spring.servicio.AutenticacionSpringService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Collections;

import javax.annotation.Priority;
import javax.servlet.ServletContext;
import javax.ws.rs.Priorities;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;

import org.springframework.context.ApplicationContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

/**
 * Transicion de la Fase III a la Fase IV.
 * - Los GET y la publicacion de resenas siguen siendo publicos.
 * - Las operaciones administrativas admiten Basic con roles Spring Security.
 * - Temporalmente tambien admiten X-API-Key para no romper el cliente REST.
 *   Este acceso heredado DEBE retirarse tras migrar el cliente.
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class SeguridadApiFilter implements ContainerRequestFilter {

    private static final String VARIABLE_CLAVE = "ALQUILAUDB_API_KEY";
    private static final String CABECERA_CLAVE = "X-API-Key";

    @Context
    private ServletContext servletContext;

    @Override
    public void filter(ContainerRequestContext solicitud) throws IOException {
        String metodo = solicitud.getMethod();
        String ruta = solicitud.getUriInfo().getPath(false);

        // Mantener la API de consulta y las resenas publicas.
        if ("GET".equals(metodo)
                || "HEAD".equals(metodo)
                || "OPTIONS".equals(metodo)) {
            return;
        }
        if ("POST".equals(metodo)
                && ruta.matches("viviendas/[^/]+/resenas")) {
            return;
        }

        // Nueva via de autenticacion con Spring Security.
        String autorizacion = solicitud.getHeaderString("Authorization");
        if (autorizacion != null && !autorizacion.trim().isEmpty()) {
            validarUsuarioSpring(solicitud, autorizacion);
            return;
        }

        // Compatibilidad TEMPORAL: API Key de la Fase III.
        validarClaveAnterior(solicitud);
    }

    private void validarUsuarioSpring(
            ContainerRequestContext solicitud, String autorizacion) {

        if (!autorizacion.regionMatches(true, 0, "Basic ", 0, 6)
                || autorizacion.length() > 4096) {
            rechazar(solicitud, Response.Status.UNAUTHORIZED,
                    "El esquema de autorizacion no es valido.");
            return;
        }

        final String usuario;
        final String contrasena;
        try {
            byte[] decodificado = Base64.getDecoder()
                    .decode(autorizacion.substring(6).trim());
            String credenciales = new String(decodificado, StandardCharsets.UTF_8);
            int separador = credenciales.indexOf(':');
            if (separador <= 0) {
                throw new IllegalArgumentException("Cabecera Basic incompleta");
            }
            usuario = credenciales.substring(0, separador);
            contrasena = credenciales.substring(separador + 1);
        } catch (IllegalArgumentException ex) {
            rechazar(solicitud, Response.Status.UNAUTHORIZED,
                    "Las credenciales enviadas no son validas.");
            return;
        }

        try {
            Object contexto = servletContext.getAttribute(
                    SpringInicioListener.CONTEXT_ATTRIBUTE);
            if (!(contexto instanceof ApplicationContext)) {
                rechazar(solicitud, Response.Status.SERVICE_UNAVAILABLE,
                        "El contexto de Spring no esta disponible.");
                return;
            }
            AutenticacionSpringService servicio =
                    ((ApplicationContext) contexto)
                            .getBean(AutenticacionSpringService.class);
            if (!servicio.estaConfigurado()) {
                rechazar(solicitud, Response.Status.SERVICE_UNAVAILABLE,
                        "Configure ALQUILAUDB_ADMIN_PASSWORD en el servidor.");
                return;
            }

            Authentication autenticacion = servicio.autenticar(usuario, contrasena);
            boolean esAdmin = autenticacion.getAuthorities().stream()
                    .anyMatch(rol -> "ROLE_ADMIN".equals(rol.getAuthority()));
            if (!esAdmin) {
                rechazar(solicitud, Response.Status.FORBIDDEN,
                        "El perfil autenticado no puede administrar viviendas.");
            }

        } catch (AuthenticationException ex) {
            rechazar(solicitud, Response.Status.UNAUTHORIZED,
                    "El usuario o la contrasena son incorrectos.");
        } catch (RuntimeException ex) {
            // Denegar por defecto ante errores imprevistos del servicio.
            rechazar(solicitud, Response.Status.SERVICE_UNAVAILABLE,
                    "No fue posible verificar la autenticacion.");
        }
    }

    private void validarClaveAnterior(ContainerRequestContext solicitud) {
        String claveConfigurada = System.getenv(VARIABLE_CLAVE);
        if (claveConfigurada == null || claveConfigurada.length() < 24) {
            rechazar(solicitud, Response.Status.SERVICE_UNAVAILABLE,
                    "El acceso administrativo no esta configurado.");
            return;
        }

        String claveRecibida = solicitud.getHeaderString(CABECERA_CLAVE);
        if (claveRecibida == null || claveRecibida.isEmpty()) {
            rechazar(solicitud, Response.Status.UNAUTHORIZED,
                    "Se requiere autenticacion administrativa.");
            return;
        }

        boolean autorizada = MessageDigest.isEqual(
                claveConfigurada.getBytes(StandardCharsets.UTF_8),
                claveRecibida.getBytes(StandardCharsets.UTF_8));
        if (!autorizada) {
            rechazar(solicitud, Response.Status.FORBIDDEN,
                    "La clave administrativa no es valida.");
        }
    }

    private void rechazar(ContainerRequestContext solicitud,
            Response.Status estado, String mensaje) {
        solicitud.abortWith(
                Response.status(estado)
                        .type(MediaType.APPLICATION_JSON)
                        .entity(Collections.singletonMap("error", mensaje))
                        .build()
        );
    }
}