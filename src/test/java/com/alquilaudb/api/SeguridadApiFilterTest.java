package com.alquilaudb.api;

import com.alquilaudb.spring.SpringInicioListener;
import com.alquilaudb.spring.servicio.AutenticacionSpringService;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletContext;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

/**
 * Pruebas unitarias del filtro REST de la Fase IV.
 *
 * No hacen peticiones HTTP reales, no leen contrasenas del entorno y no usan
 * Tomcat ni MySQL. Los usuarios y las claves son exclusivamente de prueba.
 * Se comprueba la decision del filtro mediante dobles de sus dependencias.
 */
class SeguridadApiFilterTest {

    private static final String CLAVE_ADMIN_FICTICIA = "admin-prueba-2026";
    private static final String CLAVE_VISITANTE_FICTICIA = "visitante-prueba-2026";

    @Test
    void permiteConsultarViviendasSinCredenciales() throws Exception {
        SolicitudFalsa solicitud = ejecutar("GET", "viviendas", Collections.emptyMap());
        assertNull(solicitud.respuesta);
    }

    @Test
    void permiteConsultarResenasSinCredenciales() throws Exception {
        SolicitudFalsa solicitud = ejecutar("GET", "viviendas/2/resenas", Collections.emptyMap());
        assertNull(solicitud.respuesta);
    }

    @Test
    void permiteSolicitudesHeadSinCredenciales() throws Exception {
        SolicitudFalsa solicitud = ejecutar("HEAD", "viviendas", Collections.emptyMap());
        assertNull(solicitud.respuesta);
    }

    @Test
    void permiteSolicitudesOptionsSinCredenciales() throws Exception {
        SolicitudFalsa solicitud = ejecutar("OPTIONS", "viviendas", Collections.emptyMap());
        assertNull(solicitud.respuesta);
    }

    @Test
    void permitePublicarResenasSinCredenciales() throws Exception {
        SolicitudFalsa solicitud = ejecutar(
                "POST", "viviendas/2/resenas", Collections.emptyMap());
        assertNull(solicitud.respuesta);
    }

    @Test
    void noEximeDeAutenticacionUnaRutaParecidaAResenas() throws Exception {
        SolicitudFalsa solicitud = ejecutar(
                "POST", "viviendas/2/resenas/extra", Collections.emptyMap());
        comprobarEstado(solicitud, 401);
    }

    @Test
    void rechazaRegistroSinCredenciales() throws Exception {
        SolicitudFalsa solicitud = ejecutar("POST", "viviendas", Collections.emptyMap());
        comprobarEstado(solicitud, 401);
    }

    @Test
    void rechazaLaAntiguaApiKeyComoUnicaCredencial() throws Exception {
        SolicitudFalsa solicitud = ejecutar(
                "POST", "viviendas", Map.of("X-API-Key", "clave-antigua-ficticia"));
        comprobarEstado(solicitud, 401);
    }

    @Test
    void rechazaEsquemaBearerEnOperacionesAdministrativas() throws Exception {
        SolicitudFalsa solicitud = ejecutar(
                "POST", "viviendas", Map.of("Authorization", "Bearer ejemplo"));
        comprobarEstado(solicitud, 401);
    }

    @Test
    void rechazaBasicConBase64Invalido() throws Exception {
        SolicitudFalsa solicitud = ejecutar(
                "POST", "viviendas", Map.of("Authorization", "Basic !!!"));
        comprobarEstado(solicitud, 401);
    }

    @Test
    void rechazaBasicSinSeparadorUsuarioContrasena() throws Exception {
        String malFormado = "Basic " + Base64.getEncoder().encodeToString(
                "admin-sin-separador".getBytes(StandardCharsets.UTF_8));
        SolicitudFalsa solicitud = ejecutar(
                "POST", "viviendas", Map.of("Authorization", malFormado));
        comprobarEstado(solicitud, 401);
    }

    @Test
    void rechazaBasicConUsuarioVacio() throws Exception {
        SolicitudFalsa solicitud = ejecutar(
                "POST", "viviendas", Map.of("Authorization", basic("", "clave")));
        comprobarEstado(solicitud, 401);
    }

    @Test
    void rechazaContrasenaIncorrecta() throws Exception {
        SolicitudFalsa solicitud = ejecutar("POST", "viviendas",
                Map.of("Authorization", basic("admin", "incorrecta")));
        comprobarEstado(solicitud, 401);
    }

    @Test
    void rechazaUsuarioDesconocido() throws Exception {
        SolicitudFalsa solicitud = ejecutar("POST", "viviendas",
                Map.of("Authorization", basic("desconocido", "incorrecta")));
        comprobarEstado(solicitud, 401);
    }

    @Test
    void prohibeEditarConPerfilVisitanteAutenticado() throws Exception {
        SolicitudFalsa solicitud = ejecutar("PUT", "viviendas/2",
                Map.of("Authorization", basic("visitante", CLAVE_VISITANTE_FICTICIA)));
        comprobarEstado(solicitud, 403);
    }

    @Test
    void permiteRegistrarConPerfilAdminAutenticado() throws Exception {
        SolicitudFalsa solicitud = ejecutar("POST", "viviendas",
                Map.of("Authorization", basic("admin", CLAVE_ADMIN_FICTICIA)));
        assertNull(solicitud.respuesta);
    }

    @Test
    void permiteEliminarConPerfilAdminAutenticado() throws Exception {
        SolicitudFalsa solicitud = ejecutar("DELETE", "viviendas/2",
                Map.of("Authorization", basic("admin", CLAVE_ADMIN_FICTICIA)));
        assertNull(solicitud.respuesta);
    }

    @Test
    void permiteBasicConNombreDeEsquemaEnMinusculas() throws Exception {
        String encabezado = basic("admin", CLAVE_ADMIN_FICTICIA)
                .replaceFirst("Basic", "basic");
        SolicitudFalsa solicitud = ejecutar("POST", "viviendas",
                Map.of("Authorization", encabezado));
        assertNull(solicitud.respuesta);
    }

    @Test
    void informa503SiElContextoSpringNoExiste() throws Exception {
        SolicitudFalsa solicitud = ejecutar("POST", "viviendas",
                Map.of("Authorization", basic("admin", CLAVE_ADMIN_FICTICIA)),
                null, false);
        comprobarEstado(solicitud, 503);
    }

    @Test
    void informa503SiElServicioAunNoEstaConfigurado() throws Exception {
        SolicitudFalsa solicitud = ejecutar("POST", "viviendas",
                Map.of("Authorization", basic("admin", CLAVE_ADMIN_FICTICIA)),
                new ServicioAutenticacionFalso(false), true);
        comprobarEstado(solicitud, 503);
    }

    /** Crea un encabezado Basic con contrasenas ficticias, no reales. */
    private static String basic(String usuario, String clave) {
        String par = usuario + ":" + clave;
        return "Basic " + Base64.getEncoder().encodeToString(
                par.getBytes(StandardCharsets.UTF_8));
    }

    private static void comprobarEstado(SolicitudFalsa solicitud, int esperado) {
        assertNotNull(solicitud.respuesta, "El filtro debio rechazar la solicitud");
        assertEquals(esperado, solicitud.respuesta.getStatus());
    }

    private static SolicitudFalsa ejecutar(
            String metodo, String ruta, Map<String, String> encabezados) throws Exception {
        return ejecutar(metodo, ruta, encabezados,
                new ServicioAutenticacionFalso(true), true);
    }

    private static SolicitudFalsa ejecutar(
            String metodo,
            String ruta,
            Map<String, String> encabezados,
            AutenticacionSpringService servicio,
            boolean contextoDisponible) throws Exception {

        SeguridadApiFilter filtro = new SeguridadApiFilter();
        ApplicationContext contextoSpring = contextoDisponible
                ? (ApplicationContext) Proxy.newProxyInstance(
                        ApplicationContext.class.getClassLoader(),
                        new Class<?>[]{ApplicationContext.class},
                        (proxy, metodoInvocado, argumentos) -> {
                            if ("getBean".equals(metodoInvocado.getName())) {
                                return servicio;
                            }
                            throw new UnsupportedOperationException(
                                    "Metodo inesperado del contexto: "
                                    + metodoInvocado.getName());
                        })
                : null;

        ServletContext servletContext = (ServletContext) Proxy.newProxyInstance(
                ServletContext.class.getClassLoader(),
                new Class<?>[]{ServletContext.class},
                (proxy, metodoInvocado, argumentos) -> {
                    if ("getAttribute".equals(metodoInvocado.getName())) {
                        if (SpringInicioListener.CONTEXT_ATTRIBUTE.equals(argumentos[0])) {
                            return contextoSpring;
                        }
                        return null;
                    }
                    throw new UnsupportedOperationException(
                            "Metodo inesperado de ServletContext: "
                            + metodoInvocado.getName());
                });

        // Jersey normalmente inyecta este campo; en esta prueba lo hacemos
        // explicitamente para no iniciar un servidor web.
        Field campo = SeguridadApiFilter.class.getDeclaredField("servletContext");
        campo.setAccessible(true);
        campo.set(filtro, servletContext);

        SolicitudFalsa solicitud = new SolicitudFalsa(metodo, ruta, encabezados);
        filtro.filter(solicitud.contexto);
        return solicitud;
    }

    /** Doble de Spring Security: simula cuentas y roles sin usar secretos. */
    private static final class ServicioAutenticacionFalso
            extends AutenticacionSpringService {

        private final boolean configurado;

        ServicioAutenticacionFalso(boolean configurado) {
            this.configurado = configurado;
        }

        @Override
        public boolean estaConfigurado() {
            return configurado;
        }

        @Override
        public Authentication autenticar(String usuario, String contrasena) {
            if ("admin".equals(usuario) && CLAVE_ADMIN_FICTICIA.equals(contrasena)) {
                return new UsernamePasswordAuthenticationToken(usuario, null,
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
            }
            if ("visitante".equals(usuario)
                    && CLAVE_VISITANTE_FICTICIA.equals(contrasena)) {
                return new UsernamePasswordAuthenticationToken(usuario, null,
                        Collections.singletonList(
                                new SimpleGrantedAuthority("ROLE_VISITANTE")));
            }
            throw new BadCredentialsException("Credenciales ficticias invalidas");
        }
    }

    /** Implementa solo los metodos que el filtro utiliza. */
    private static final class SolicitudFalsa {
        private final String metodo;
        private final String ruta;
        private final Map<String, String> encabezados;
        private final ContainerRequestContext contexto;
        private Response respuesta;

        SolicitudFalsa(String metodo, String ruta, Map<String, String> encabezados) {
            this.metodo = metodo;
            this.ruta = ruta;
            this.encabezados = new HashMap<>(encabezados);

            UriInfo informacion = (UriInfo) Proxy.newProxyInstance(
                    UriInfo.class.getClassLoader(), new Class<?>[]{UriInfo.class},
                    (proxy, metodoInvocado, argumentos) -> {
                        if ("getPath".equals(metodoInvocado.getName())) {
                            return this.ruta;
                        }
                        throw new UnsupportedOperationException(
                                "Metodo inesperado de UriInfo: "
                                + metodoInvocado.getName());
                    });

            this.contexto = (ContainerRequestContext) Proxy.newProxyInstance(
                    ContainerRequestContext.class.getClassLoader(),
                    new Class<?>[]{ContainerRequestContext.class},
                    (proxy, metodoInvocado, argumentos) -> {
                        switch (metodoInvocado.getName()) {
                            case "getMethod":
                                return this.metodo;
                            case "getUriInfo":
                                return informacion;
                            case "getHeaderString":
                                return this.encabezados.get(String.valueOf(argumentos[0]));
                            case "abortWith":
                                this.respuesta = (Response) argumentos[0];
                                return null;
                            default:
                                throw new UnsupportedOperationException(
                                        "Metodo inesperado de ContainerRequestContext: "
                                        + metodoInvocado.getName());
                        }
                    });
        }
    }
}