package com.alquilaudb.spring;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

@WebListener
public class SpringInicioListener implements ServletContextListener {

    public static final String CONTEXT_ATTRIBUTE =
            "alquilaudb.springContext";

    private AnnotationConfigApplicationContext springContext;

    @Override
    public void contextInitialized(ServletContextEvent event) {

        springContext =
                new AnnotationConfigApplicationContext(SpringConfig.class);

        event.getServletContext().setAttribute(
                CONTEXT_ATTRIBUTE,
                springContext
        );

    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {

        event.getServletContext().removeAttribute(CONTEXT_ATTRIBUTE);

        if (springContext != null) {
            springContext.close();
        }
    }
}