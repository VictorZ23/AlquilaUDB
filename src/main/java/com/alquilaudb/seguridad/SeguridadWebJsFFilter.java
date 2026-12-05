package com.alquilaudb.seguridad;

import com.alquilaudb.spring.SpringInicioListener;
import com.alquilaudb.spring.servicio.AutenticacionSpringService;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.context.ApplicationContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

/**
 * Control de acceso web de la Fase IV (JSF y JSP/Servlet).
 * Solo ADMIN puede abrir formularios administrativos o ejecutar escrituras.
 * Las consultas y filtros permanecen publicos.
 *
 * La eliminacion JSF se confirma en una pantalla protegida y se ejecuta
 * mediante POST con token CSRF de sesion. La lista JSF y sus filtros
 * permanecen publicos. HTTP Basic requiere HTTPS fuera de localhost.
 */
@WebFilter(filterName = "SeguridadWebJsFFilter", urlPatterns = "/*")
public class SeguridadWebJsFFilter implements Filter {

    @Override
    public void doFilter(ServletRequest solicitud, ServletResponse respuesta,
                         FilterChain cadena) throws IOException, ServletException {

        if (!(solicitud instanceof HttpServletRequest)
                || !(respuesta instanceof HttpServletResponse)) {
            cadena.doFilter(solicitud, respuesta);
            return;
        }

        HttpServletRequest req = (HttpServletRequest) solicitud;
        HttpServletResponse resp = (HttpServletResponse) respuesta;

        // Usar la ruta normalizada por el contenedor, no getRequestURI(),
        // para evitar que parametros de ruta como ;jsessionid eludan el filtro.
        String ruta = req.getServletPath();
        if (req.getPathInfo() != null) {
            ruta += req.getPathInfo();
        }
        if (!requiereAdmin(req, ruta)) {
            cadena.doFilter(solicitud, respuesta);
            return;
        }

        resp.setHeader("Cache-Control", "no-store");

        // Seguridad defensiva: no transmitir credenciales Basic en texto
        // claro por una conexion remota.
        if (!req.isSecure() && !esAccesoLocal(req.getRemoteAddr())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Acceso administrativo permitido solo por HTTPS o localhost.");
            return;
        }

        String cabecera = req.getHeader("Authorization");
        if (cabecera == null || !cabecera.regionMatches(true, 0, "Basic ", 0, 6)
                || cabecera.length() > 4096) {
            solicitarIdentificacion(resp);
            return;
        }

        final String usuario;
        final String clave;
        try {
            byte[] datos = Base64.getDecoder().decode(cabecera.substring(6).trim());
            String credenciales = new String(datos, StandardCharsets.UTF_8);
            int separador = credenciales.indexOf(':');
            if (separador <= 0) {
                solicitarIdentificacion(resp);
                return;
            }
            usuario = credenciales.substring(0, separador);
            clave = credenciales.substring(separador + 1);
        } catch (IllegalArgumentException ex) {
            solicitarIdentificacion(resp);
            return;
        }

        Object contexto = req.getServletContext()
                .getAttribute(SpringInicioListener.CONTEXT_ATTRIBUTE);
        if (!(contexto instanceof ApplicationContext)) {
            resp.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "El contexto de Spring no esta disponible.");
            return;
        }

        try {
            AutenticacionSpringService servicio = ((ApplicationContext) contexto)
                    .getBean(AutenticacionSpringService.class);

            if (!servicio.estaConfigurado()) {
                resp.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "Falta configurar ALQUILAUDB_ADMIN_PASSWORD.");
                return;
            }

            Authentication autenticacion = servicio.autenticar(usuario, clave);
            boolean administrador = autenticacion.isAuthenticated()
                    && autenticacion.getAuthorities().stream()
                            .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));

            if (!administrador) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "El usuario no tiene permisos de ADMIN.");
                return;
            }
        } catch (AuthenticationException ex) {
            solicitarIdentificacion(resp);
            return;
        } catch (RuntimeException ex) {
            resp.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "No fue posible verificar la autenticacion.");
            return;
        }

        // Continuar al recurso original fuera del try para no ocultar sus errores.
        cadena.doFilter(solicitud, respuesta);
    }

    private boolean requiereAdmin(HttpServletRequest req, String ruta) {
        // JSF: tanto GET como POST de formularios administrativos.
        if ("/editar-vivienda.xhtml".equals(ruta)
                || "/registrar-vivienda.xhtml".equals(ruta)
                || "/faces/editar-vivienda.xhtml".equals(ruta)
                || "/faces/registrar-vivienda.xhtml".equals(ruta)) {
            return true;
        }

        // JSF: pantalla separada para confirmar eliminacion mediante POST.
        if ("/confirmar-eliminacion.xhtml".equals(ruta)
                || "/faces/confirmar-eliminacion.xhtml".equals(ruta)) {
            return true;
        }

        // JSP: impedir abrir directamente el formulario de alta/edicion.
        if ("/formulario-vivienda.jsp".equals(ruta)) {
            return true;
        }

        if ("/vivienda".equals(ruta)) {
            // Todos los envios del formulario JSP crean o actualizan registros.
            if ("POST".equalsIgnoreCase(req.getMethod())) {
                return true;
            }

            if ("GET".equalsIgnoreCase(req.getMethod())) {
                String accion = req.getParameter("accion");
                // Listar y mostrar detalle son consultas publicas.
                // Editar muestra formulario; eliminar modifica la BD.
                return "editar".equals(accion) || "eliminar".equals(accion);
            }
        }

        return false;
    }

    private boolean esAccesoLocal(String direccion) {
        return "127.0.0.1".equals(direccion)
                || "0:0:0:0:0:0:0:1".equals(direccion)
                || "::1".equals(direccion);
    }

    private void solicitarIdentificacion(HttpServletResponse resp)
            throws IOException {
        resp.setHeader("WWW-Authenticate", "Basic realm=\"AlquilaUDB Administracion\"");
        resp.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                "Se requiere un usuario ADMIN autenticado.");
    }
}