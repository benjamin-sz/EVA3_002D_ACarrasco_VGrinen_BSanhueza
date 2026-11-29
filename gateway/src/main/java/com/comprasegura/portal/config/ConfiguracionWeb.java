package com.comprasegura.portal.config;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.client.RestClient;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class ConfiguracionWeb {

    /**
     * CORS de todo el sistema: el navegador solo habla con el gateway, asi que este es el unico
     * lugar donde se configura (el backend no tiene CORS). Los origenes permitidos salen de
     * la propiedad cors.allowed-origins (variable CORS_ALLOWED_ORIGINS), separados por coma.
     * Al ser un filtro de maxima prioridad, las peticiones preflight (OPTIONS) se responden
     * aqui mismo y nunca llegan al backend.
     */
    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public CorsFilter corsFilter(@Value("${cors.allowed-origins}") String origenes) {
        List<String> permitidos = Arrays.stream(origenes.split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).toList();

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(permitidos);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Content-Type", "Accept", "Authorization"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/api/**", config);
        return new CorsFilter(fuente);
    }

    @Bean
    public RestClient restClient() {
        return RestClient.create();
    }
}
