package com.gamebot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        // Domínio autorizado a consultar o backend.
        configuration.setAllowedOrigins(
                List.of("https://gamebot-produ1.vercel.app")
        );

        // Métodos permitidos.
        configuration.setAllowedMethods(
                List.of("GET", "OPTIONS")
        );

        // Cabeçalhos permitidos.
        configuration.setAllowedHeaders(
                List.of("Content-Type", "Accept")
        );

        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .cors(cors -> cors.configurationSource(
                        corsConfigurationSource()
                ))

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        // Consultas públicas do site.
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/publico/**",
                                "/api/ping"
                        ).permitAll()

                        // Permite as requisições de preflight CORS.
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Todo o restante continua bloqueado.
                        .anyRequest().denyAll()
                );

        return http.build();
    }
}

