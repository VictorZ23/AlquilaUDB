package com.alquilaudb.controller;

import com.alquilaudb.dao.ViviendaDAO;
import com.alquilaudb.model.Vivienda;
import com.alquilaudb.seguridad.CsrfVivienda;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Controlador JSP/JDBC. Las acciones administrativas requieren ROLE_ADMIN
 * a traves de SeguridadWebJsFFilter y token CSRF en todos los POST.
 */
@WebServlet(name = "ViviendaServlet", urlPatterns = {"/vivienda"})
public class ViviendaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        // Nunca borrar mediante GET, aunque las credenciales sean de ADMIN.
        if ("eliminar".equals(accion)) {
            response.setHeader("Allow", "POST");
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                    "La eliminacion requiere POST y un token CSRF valido.");
            return;
        }

        ViviendaDAO dao = new ViviendaDAO();

        if ("detalle".equals(accion)) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                Vivienda vivienda = dao.buscarPorId(id);
                if (vivienda != null) {
                    request.setAttribute("vivienda", vivienda);
                    request.getRequestDispatcher("/detalle-vivienda.jsp")
                            .forward(request, response);
                    return;
                }
            } catch (NumberFormatException e) {
                // Conserva el comportamiento anterior: mostrar listado.
            }
        }

        if ("editar".equals(accion)) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                Vivienda vivienda = dao.buscarPorId(id);
                if (vivienda != null) {
                    request.setAttribute("vivienda", vivienda);
                    request.getRequestDispatcher("/formulario-vivienda.jsp")
                            .forward(request, response);
                    return;
                }
            } catch (NumberFormatException e) {
                // Conserva el comportamiento anterior: mostrar listado.
            }
        }

        List<Vivienda> viviendas = dao.listar();
        request.setAttribute("viviendas", viviendas);
        request.getRequestDispatcher("/viviendas.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");

        // La autenticacion ADMIN del POST /vivienda se realiza en el filtro web.
        // Ademas, CADA operacion que cambia datos debe validar el token.
        if (!CsrfVivienda.tokenValido(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Token CSRF ausente o incorrecto. Recarga el formulario.");
            return;
        }

        String accion = request.getParameter("accion");
        ViviendaDAO dao = new ViviendaDAO();

        // La eliminacion ahora requiere POST autenticado + token CSRF.
        if ("eliminar".equals(accion)) {
            int id;
            try {
                id = Integer.parseInt(request.getParameter("id"));
                if (id < 1) {
                    throw new NumberFormatException("ID no positivo");
                }
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "El identificador de vivienda no es valido.");
                return;
            }

            boolean eliminado = dao.eliminar(id);
            response.sendRedirect(request.getContextPath()
                    + "/vivienda?mensaje=" + (eliminado ? "eliminada" : "error"));
            return;
        }

        // Registro y actualizacion: mantener la validacion de la Fase I.
        String idTexto = request.getParameter("id");
        String titulo = request.getParameter("titulo");
        String tipo = request.getParameter("tipo");
        String direccion = request.getParameter("direccion");
        String zona = request.getParameter("zona");
        String precioTexto = request.getParameter("precio");
        String habitacionesTexto = request.getParameter("habitaciones");
        String descripcion = request.getParameter("descripcion");
        boolean disponible = request.getParameter("disponible") != null;

        List<String> errores = new ArrayList<>();
        if (titulo == null || titulo.trim().isEmpty()) {
            errores.add("El título es obligatorio.");
        }
        if (direccion == null || direccion.trim().isEmpty()) {
            errores.add("La dirección es obligatoria.");
        }
        if (zona == null || zona.trim().isEmpty()) {
            errores.add("La zona es obligatoria.");
        }
        if (tipo == null || (!tipo.equals("Casa")
                && !tipo.equals("Apartamento") && !tipo.equals("Habitación"))) {
            errores.add("Debe seleccionar un tipo de vivienda válido.");
        }

        double precio = 0;
        try {
            precio = Double.parseDouble(precioTexto);
            if (!Double.isFinite(precio) || precio <= 0) {
                errores.add("El precio debe ser un número finito mayor que cero.");
            }
        } catch (NullPointerException | NumberFormatException e) {
            errores.add("El precio debe ser un número válido.");
        }

        int habitaciones = 0;
        try {
            habitaciones = Integer.parseInt(habitacionesTexto);
            if (habitaciones < 1) {
                errores.add("La vivienda debe tener al menos una habitación.");
            }
        } catch (NumberFormatException e) {
            errores.add("La cantidad de habitaciones debe ser un número válido.");
        }

        Vivienda vivienda = new Vivienda();
        vivienda.setTitulo(titulo);
        vivienda.setTipo(tipo);
        vivienda.setDireccion(direccion);
        vivienda.setZona(zona);
        vivienda.setPrecio(precio);
        vivienda.setHabitaciones(habitaciones);
        vivienda.setDescripcion(descripcion);
        vivienda.setDisponible(disponible);

        if (idTexto != null && !idTexto.trim().isEmpty()) {
            try {
                vivienda.setId(Integer.parseInt(idTexto));
            } catch (NumberFormatException e) {
                errores.add("El identificador de la vivienda no es válido.");
            }
        }

        if (!errores.isEmpty()) {
            request.setAttribute("errores", errores);
            request.setAttribute("vivienda", vivienda);
            request.getRequestDispatcher("/formulario-vivienda.jsp")
                    .forward(request, response);
            return;
        }

        if (idTexto != null && !idTexto.trim().isEmpty()) {
            boolean actualizado = dao.actualizar(vivienda);
            response.sendRedirect(request.getContextPath()
                    + "/vivienda?mensaje=" + (actualizado ? "actualizada" : "error"));
        } else {
            boolean insertado = dao.insertar(vivienda);
            response.sendRedirect(request.getContextPath()
                    + "/vivienda?mensaje=" + (insertado ? "creada" : "error"));
        }
    }
}
