package com.alquilaudb.spring;

import com.alquilaudb.spring.servicio.ReglasViviendaService;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.context.ApplicationContext;

@WebServlet("/spring/estado")
public class SpringEstadoServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        Object contexto = getServletContext().getAttribute(
                SpringInicioListener.CONTEXT_ATTRIBUTE
        );

        if (!(contexto instanceof ApplicationContext)) {
            response.sendError(
                    HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "El contexto de Spring no esta disponible"
            );
            return;
        }

        ApplicationContext spring = (ApplicationContext) contexto;

        ReglasViviendaService servicio =
                spring.getBean(ReglasViviendaService.class);

        boolean viviendaCorrecta =
                servicio.datosValidos(250.00, 2);

        boolean viviendaIncorrecta =
                servicio.datosValidos(-25.00, 0);

        response.setContentType("text/plain;charset=UTF-8");

        PrintWriter out = response.getWriter();

        out.println("SPRING ACTIVO EN ALQUILAUDB");
        out.println();
        out.println("Servicio: ReglasViviendaService");
        out.println("Vivienda valida: " + viviendaCorrecta);
        out.println("Vivienda invalida: " + viviendaIncorrecta);
    }
}