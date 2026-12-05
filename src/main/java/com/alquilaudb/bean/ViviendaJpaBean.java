package com.alquilaudb.bean;

import com.alquilaudb.jpa.ViviendaJpaDAO;
import com.alquilaudb.model.Vivienda;
import com.alquilaudb.seguridad.CsrfVivienda;
import com.alquilaudb.spring.SpringInicioListener;
import com.alquilaudb.spring.servicio.AutenticacionSpringService;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;
import org.springframework.context.ApplicationContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

@Named("viviendaJpaBean")
@ViewScoped
public class ViviendaJpaBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER =
            Logger.getLogger(ViviendaJpaBean.class.getName());

    @Inject
    private ViviendaJpaDAO viviendaJpaDAO;

    private List<Vivienda> viviendas;

    private String textoBusqueda = "";
    private String tipoFiltro = "";
    private boolean soloDisponibles = false;

    // CONSULTAR VIVIENDAS CON FILTROS (ACCESO PUBLICO)
    public List<Vivienda> getViviendas() {
        if (viviendas == null) {
            viviendas = viviendaJpaDAO.buscar(
                    textoBusqueda,
                    tipoFiltro,
                    soloDisponibles
            );
        }
        return viviendas;
    }

    // APLICAR BUSQUEDA (ACCESO PUBLICO)
    public void buscar() {
        viviendas = null;
    }

    // RESTABLECER FILTROS (ACCESO PUBLICO)
    public void limpiarFiltros() {
        textoBusqueda = "";
        tipoFiltro = "";
        soloDisponibles = false;
        viviendas = null;
    }

    // ELIMINAR VIVIENDA: VERIFICAR ADMIN ANTES DE LLAMAR AL DAO
    public String eliminar(int id) {

        if (!puedeEliminar()) {
            viviendas = null;
            return null;
        }

        HttpServletRequest req = (HttpServletRequest)
                FacesContext.getCurrentInstance().getExternalContext().getRequest();
        if (!"POST".equalsIgnoreCase(req.getMethod())
                || !CsrfVivienda.tokenValido(req)) {
            mostrarError("Solicitud rechazada: falta un token CSRF valido.");
            viviendas = null;
            return null;
        }

        try {
            viviendaJpaDAO.eliminar(id);
            return "/viviendas-jpa.xhtml?faces-redirect=true";

        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
            viviendas = null;
            return null;

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            viviendas = null;
            return null;

        } catch (RuntimeException e) {
            LOGGER.log(
                    Level.SEVERE,
                    "Error al eliminar la vivienda con ID: " + id,
                    e
            );
            mostrarError(
                    "No se pudo eliminar la vivienda. "
                    + "Comprueba las restricciones de la base de datos."
            );
            viviendas = null;
            return null;
        }
    }

    /**
     * Invocado por el formulario protegido de confirmacion. El identificador
     * se recibe como parametro POST; un valor invalido nunca llega al DAO.
     */
    public String eliminarConfirmada() {
        FacesContext faces = FacesContext.getCurrentInstance();
        if (faces == null) {
            return null;
        }
        String idTexto = faces.getExternalContext().getRequestParameterMap()
                .get("idEliminar");
        try {
            int id = Integer.parseInt(idTexto);
            if (id <= 0) {
                mostrarError("El identificador de la vivienda no es valido.");
                return null;
            }
            return eliminar(id);
        } catch (NumberFormatException ex) {
            mostrarError("El identificador de la vivienda no es valido.");
            return null;
        }
    }

    /** Token CSRF compartido con los formularios JSP de la misma sesion. */
    public String getCsrfToken() {
        FacesContext faces = FacesContext.getCurrentInstance();
        if (faces == null || !(faces.getExternalContext().getRequest()
                instanceof HttpServletRequest)) {
            return "";
        }
        HttpServletRequest req = (HttpServletRequest)
                faces.getExternalContext().getRequest();
        return CsrfVivienda.obtenerToken(req);
    }

    /**
     * Muestra el identificador de la confirmacion tanto en GET como en POST.
     * En el GET llega como "id" en la URL; al enviar el formulario JSF,
     * el parametro de la URL puede desaparecer y se conserva "idEliminar".
     * La autorizacion y la validacion CSRF se hacen en eliminar(), no aqui.
     */
    public String getIdParaEliminar() {
        FacesContext faces = FacesContext.getCurrentInstance();
        if (faces == null) {
            return "";
        }
        java.util.Map<String, String> parametros = faces.getExternalContext()
                .getRequestParameterMap();
        String idTexto = parametros.get("id");
        if (idTexto == null || idTexto.trim().isEmpty()) {
            idTexto = parametros.get("idEliminar");
        }
        try {
            int id = Integer.parseInt(idTexto);
            return id > 0 ? Integer.toString(id) : "";
        } catch (NumberFormatException ex) {
            return "";
        }
    }

    /**
     * Verificacion DEL LADO SERVIDOR. No depende de botones visibles ni de
     * parametros manipulables de la pagina. Reutiliza el mismo servicio Spring
     * Security que utiliza la API REST. Ante cualquier error, deniega el borrado.
     *
     * Los usuarios ADMIN deben enviar Authorization: Basic en esta solicitud.
     * Se mantiene la lista publica para no bloquear filtros JSF/AJAX.
     */
    private boolean puedeEliminar() {
        FacesContext faces = FacesContext.getCurrentInstance();
        if (faces == null || !(faces.getExternalContext().getRequest()
                instanceof HttpServletRequest)) {
            return false;
        }

        HttpServletRequest req =
                (HttpServletRequest) faces.getExternalContext().getRequest();

        if (!req.isSecure() && !esAccesoLocal(req.getRemoteAddr())) {
            mostrarError("La administracion requiere HTTPS o localhost.");
            return false;
        }

        String cabecera = req.getHeader("Authorization");
        if (cabecera == null || cabecera.length() > 4096
                || !cabecera.regionMatches(true, 0, "Basic ", 0, 6)) {
            mostrarError("Debes identificarte como ADMIN para eliminar viviendas.");
            return false;
        }

        final String usuario;
        final String clave;
        try {
            byte[] bytes = Base64.getDecoder().decode(
                    cabecera.substring(6).trim());
            String texto = new String(bytes, StandardCharsets.UTF_8);
            int posicion = texto.indexOf(':');
            if (posicion <= 0) {
                mostrarError("Credenciales administrativas no validas.");
                return false;
            }
            usuario = texto.substring(0, posicion);
            clave = texto.substring(posicion + 1);
        } catch (IllegalArgumentException ex) {
            mostrarError("Credenciales administrativas no validas.");
            return false;
        }

        try {
            Object objeto = req.getServletContext().getAttribute(
                    SpringInicioListener.CONTEXT_ATTRIBUTE);
            if (!(objeto instanceof ApplicationContext)) {
                mostrarError("La autenticacion de Spring no esta disponible.");
                return false;
            }

            AutenticacionSpringService servicio =
                    ((ApplicationContext) objeto).getBean(
                            AutenticacionSpringService.class);
            if (!servicio.estaConfigurado()) {
                mostrarError("La autenticacion administrativa no esta configurada.");
                return false;
            }

            Authentication autenticacion = servicio.autenticar(usuario, clave);
            boolean admin = autenticacion.isAuthenticated()
                    && autenticacion.getAuthorities().stream()
                            .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
            if (!admin) {
                mostrarError("El perfil autenticado no tiene permisos de ADMIN.");
                return false;
            }
            return true;

        } catch (AuthenticationException ex) {
            mostrarError("El usuario o la contrasena son incorrectos.");
            return false;
        } catch (RuntimeException ex) {
            LOGGER.log(Level.WARNING,
                    "No se pudo verificar la autorizacion de eliminacion JSF", ex);
            mostrarError("No se pudo comprobar la autorizacion administrativa.");
            return false;
        }
    }

    private boolean esAccesoLocal(String direccion) {
        return "127.0.0.1".equals(direccion)
                || "0:0:0:0:0:0:0:1".equals(direccion)
                || "::1".equals(direccion);
    }

    // MOSTRAR MENSAJES DE ERROR
    private void mostrarError(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(
                null,
                new FacesMessage(
                        FacesMessage.SEVERITY_ERROR,
                        mensaje,
                        null
                )
        );
    }

    public String getTextoBusqueda() {
        return textoBusqueda;
    }

    public void setTextoBusqueda(String textoBusqueda) {
        this.textoBusqueda = textoBusqueda;
    }

    public String getTipoFiltro() {
        return tipoFiltro;
    }

    public void setTipoFiltro(String tipoFiltro) {
        this.tipoFiltro = tipoFiltro;
    }

    public boolean isSoloDisponibles() {
        return soloDisponibles;
    }

    public void setSoloDisponibles(boolean soloDisponibles) {
        this.soloDisponibles = soloDisponibles;
    }
}