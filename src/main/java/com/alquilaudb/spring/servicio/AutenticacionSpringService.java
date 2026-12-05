package com.alquilaudb.spring.servicio;

import java.util.Collections;
import javax.annotation.PostConstruct;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Fase IV: credenciales de prueba leidas del entorno, nunca del repositorio.
 * Spring Security autentica y asigna las autoridades ROLE_ADMIN / ROLE_VISITANTE.
 * La autorizacion sobre los endpoints se realiza en SeguridadApiFilter.
 * Solucion educativa para uso local; no publicar sobre HTTP.
 */
@Service
public class AutenticacionSpringService {

    private AuthenticationManager autenticador;

    @PostConstruct
    public void iniciar() {
        String claveAdmin = System.getenv("ALQUILAUDB_ADMIN_PASSWORD");

        // El proyecto debe seguir arrancando aunque aun no se haya
        // configurado la autenticacion nueva. En ese caso se deniega
        // el uso de Basic hasta que se establezcan las variables.
        if (claveAdmin == null || claveAdmin.length() < 12) {
            return;
        }

        PasswordEncoder encoder = new BCryptPasswordEncoder(10);
        final UserDetails admin = User.withUsername("admin")
                .password(encoder.encode(claveAdmin))
                .roles("ADMIN")
                .build();

        String claveVisitante = System.getenv("ALQUILAUDB_VISITANTE_PASSWORD");
        final UserDetails visitante =
                claveVisitante != null && claveVisitante.length() >= 12
                        ? User.withUsername("visitante")
                                .password(encoder.encode(claveVisitante))
                                .roles("VISITANTE")
                                .build()
                        : null;

        UserDetailsService usuarios = nombre -> {
            if (admin.getUsername().equals(nombre)) {
                return admin;
            }
            if (visitante != null && visitante.getUsername().equals(nombre)) {
                return visitante;
            }
            throw new UsernameNotFoundException("Usuario no encontrado");
        };

        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider();
        proveedor.setUserDetailsService(usuarios);
        proveedor.setPasswordEncoder(encoder);

        autenticador = new ProviderManager(Collections.singletonList(proveedor));
    }

    public boolean estaConfigurado() {
        return autenticador != null;
    }

    public Authentication autenticar(String usuario, String contrasena) {
        if (!estaConfigurado()) {
            throw new IllegalStateException(
                    "No se ha configurado la autenticacion de Spring Security."
            );
        }
        return autenticador.authenticate(
                new UsernamePasswordAuthenticationToken(usuario, contrasena)
        );
    }
}