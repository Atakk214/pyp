package com.sistemapyp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * ============================================================================
 * SISTEMA DE PROMOCIÓN Y PREVENCIÓN EN SALUD (SISTEMA PyP)
 * CONFIGURACIÓN DE HASH DE CONTRASEÑAS CON BCRYPT
 * ============================================================================
 * Registra un Bean de PasswordEncoder basado en BCrypt para que Spring Boot
 * pueda inyectarlo en los servicios (por ejemplo, UsuarioService).
 */
@Configuration
public class PasswordConfig {

    /**
     * Crea una única instancia de BCryptPasswordEncoder para toda la aplicación.
     * - encode(textoPlano): genera el hash seguro de la contraseña.
     * - matches(textoPlano, hashGuardado): verifica si la contraseña coincide.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
