package com.greysistore.admin;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * La tienda es pública; solo el panel /admin pide usuario y clave.
 * La clave se pone en la variable de entorno ADMIN_CLAVE. Si no existe, se genera
 * una al arrancar y se muestra en la consola.
 */
@Configuration
public class SeguridadConfig {

    private static final Logger log = LoggerFactory.getLogger(SeguridadConfig.class);

    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/admin/**").authenticated()
                        .anyRequest().permitAll())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    UserDetailsService administradora(@Value("${tienda.admin.usuario:greysi}") String usuario,
                                      @Value("${tienda.admin.clave:}") String clave,
                                      PasswordEncoder encoder) {
        if (clave == null || clave.isBlank()) {
            clave = UUID.randomUUID().toString().substring(0, 12);
            log.warn("No hay ADMIN_CLAVE. Clave temporal del panel /admin/reservas -> usuario: {}  clave: {}",
                    usuario, clave);
        }
        return new InMemoryUserDetailsManager(
                User.withUsername(usuario).password(encoder.encode(clave)).roles("ADMIN").build());
    }
}
