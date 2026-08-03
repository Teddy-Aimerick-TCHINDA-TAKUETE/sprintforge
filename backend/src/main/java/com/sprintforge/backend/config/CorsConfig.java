package com.sprintforge.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Autorise explicitement le client web React a appeler l'API depuis une autre
 * origine.
 * <p>
 * Dans le deploiement Docker par defaut, Nginx relaie {@code /api/**} vers le
 * backend (voir {@code web-client/nginx.conf}) : du point de vue du navigateur,
 * tout reste sur la meme origine et CORS n'entre jamais en jeu. Cette
 * configuration reste neanmoins utile - et attendue dans une architecture
 * frontend/backend separee - pour le developpement local direct
 * ({@code npm run dev} appelant {@code localhost:8080} sans passer par le
 * proxy Vite) ou un futur deploiement ou les deux services vivraient sur des
 * domaines distincts.
 */
@Configuration
public class CorsConfig {

    @Value("${app.cors.allowed-origins}")
    private List<String> allowedOrigins;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
}
