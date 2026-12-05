package com.alquilaudb.spring.servicio;

import java.util.Collections;
import javax.annotation.PostConstruct;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Fase IV: autenticacion con credenciales del entorno y roles ADMIN/VISITANTE.
 *
 * IMPORTANTE: se genera un UserDetails NUEVO en cada consulta. Por defecto,
 * ProviderManager borra las credenciales del principal autenticado. Reutilizar
 * una unica instancia de User provocaba el error "Empty encoded password"
 * despues de la primera autenticacion correcta.
 *
 * Ejemplo academico para localhost. HTTP Basic requiere HTTPS en despliegues
 * externos y controles adicionales (CSRF, limitacion de intentos, etc.).
 */
@Service
public class AutenticacionSpringService {

    private AuthenticationManager autenticador;

    @PostConstruct
    public void iniciar() {
        iniciarConCredenciales(
                System.getenv("ALQUILAUDB_ADMIN_PASSWORD"),
                System.getenv("ALQUILAUDB_VISITANTE_PASSWORD")
        );
    }

    // Acceso de paquete: facilita pruebas JUnit sin leer secretos reales.
    void iniciarConCredenciales(String claveAdmin, String claveVisitante) {
        autenticador = null;

        // Mantener el comportamiento original: arrancar sin credenciales,
        // pero denegar todas las autenticaciones administrativas.
        if (claveAdmin == null || claveAdmin.length() < 12) {
            return;
        }

        PasswordEncoder encoder = new BCryptPasswordEncoder(10);
        final String hashAdmin = encoder.encode(claveAdmin);
        final String hashVisitante =
                claveVisitante != null && claveVisitante.length() >= 12
                        ? encoder.encode(claveVisitante)
                        : null;

        UserDetailsService usuarios = nombre -> {
            if ("admin".equals(nombre)) {
                // No reutilizar la instancia User: el autenticador borra
                // sus credenciales tras una autenticacion correcta.
                return User.withUsername("admin")
                        .password(hashAdmin)
                        .roles("ADMIN")
                        .build();
            }
            if ("visitante".equals(nombre) && hashVisitante != null) {
                return User.withUsername("visitante")
                        .password(hashVisitante)
                        .roles("VISITANTE")
                        .build();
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
