package com.alquilaudb.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * Token CSRF vinculado a la sesion HTTP para los formularios JSP.
 * La autenticacion ADMIN se comprueba separadamente en SeguridadWebJsFFilter.
 * Los tokens nunca se envian en URL ni se guardan en localStorage.
 */
public final class CsrfVivienda {

    private static final String ATRIBUTO = "ALQUILAUDB_CSRF_JSP";
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private CsrfVivienda() {
    }

    /** Genera una sola vez por sesion un token impredecible. */
    public static String obtenerToken(HttpServletRequest request) {
        HttpSession sesion = request.getSession(true);
        synchronized (sesion) {
            Object existente = sesion.getAttribute(ATRIBUTO);
            if (existente instanceof String) {
                return (String) existente;
            }
            byte[] bytes = new byte[32];
            ALEATORIO.nextBytes(bytes);
            String token = Base64.getUrlEncoder()
                    .withoutPadding().encodeToString(bytes);
            sesion.setAttribute(ATRIBUTO, token);
            return token;
        }
    }

    /** Rechaza sesiones inexistentes y tokens omitidos o incorrectos. */
    public static boolean tokenValido(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        String recibido = request.getParameter("csrfToken");
        if (sesion == null || recibido == null || recibido.length() > 128) {
            return false;
        }
        Object guardado = sesion.getAttribute(ATRIBUTO);
        if (!(guardado instanceof String)) {
            return false;
        }
        return MessageDigest.isEqual(
                ((String) guardado).getBytes(StandardCharsets.UTF_8),
                recibido.getBytes(StandardCharsets.UTF_8)
        );
    }
}
