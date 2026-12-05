package com.alquilaudb.api;

import com.alquilaudb.spring.SpringInicioListener;
import com.alquilaudb.spring.servicio.AutenticacionSpringService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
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
 * Fase IV: autenticacion con Spring Security Core y autorizacion por roles.
 * Las consultas y las resenas son publicas. Las escrituras de viviendas
 * exigen un usuario autenticado con ROLE_ADMIN.
 *
 * La antigua cabecera X-API-Key ya no concede acceso administrativo.
 * HTTP Basic es solo para pruebas locales: para acceso externo se requiere HTTPS.
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class SeguridadApiFilter implements ContainerRequestFilter {

    @Context
    private ServletContext servletContext;

    @Override
    public void filter(ContainerRequestContext solicitud) throws IOException {
        String metodo = solicitud.getMethod();
        String ruta = solicitud.getUriInfo().getPath(false);

        // Mantener las operaciones de lectura publicas, como en la Fase III.
        if ("GET".equals(metodo)
                || "HEAD".equals(metodo)
                || "OPTIONS".equals(metodo)) {
            return;
        }

        // Las resenas se pueden publicar sin iniciar sesion.
        if ("POST".equals(metodo)
                && ruta.matches("viviendas/[^/]+/resenas")) {
            return;
        }

        // Todas las demas operaciones requieren un administrador autenticado.
        // La cabecera X-API-Key ya NO se examina.
        String autorizacion = solicitud.getHeaderString("Authorization");

        if (autorizacion == null || autorizacion.trim().isEmpty()) {
            rechazar(solicitud, Response.Status.UNAUTHORIZED,
                    "Se requiere autenticacion administrativa.");
            return;
        }

        autenticarYAutorizar(solicitud, autorizacion);
    }

    private void autenticarYAutorizar(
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
            byte[] bytes = Base64.getDecoder()
                    .decode(autorizacion.substring(6).trim());
            String credenciales = new String(bytes, StandardCharsets.UTF_8);
            int separador = credenciales.indexOf(':');

            if (separador <= 0) {
                throw new IllegalArgumentException("Credenciales incompletas");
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

            Authentication autenticacion =
                    servicio.autenticar(usuario, contrasena);

            boolean esAdministrador = autenticacion.getAuthorities()
                    .stream()
                    .anyMatch(rol -> "ROLE_ADMIN".equals(rol.getAuthority()));

            if (!esAdministrador) {
                rechazar(solicitud, Response.Status.FORBIDDEN,
                        "El perfil autenticado no puede administrar viviendas.");
            }
        } catch (AuthenticationException ex) {
            rechazar(solicitud, Response.Status.UNAUTHORIZED,
                    "El usuario o la contrasena son incorrectos.");
        } catch (RuntimeException ex) {
            rechazar(solicitud, Response.Status.SERVICE_UNAVAILABLE,
                    "No fue posible verificar la autenticacion.");
        }
    }

    private void rechazar(
            ContainerRequestContext solicitud,
            Response.Status estado,
            String mensaje) {

        solicitud.abortWith(
                Response.status(estado)
                        .type(MediaType.APPLICATION_JSON)
                        .entity(Collections.singletonMap("error", mensaje))
                        .build()
        );
    }
}
