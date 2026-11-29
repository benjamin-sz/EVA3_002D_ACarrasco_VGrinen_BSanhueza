package cl.comprasegura.api.config;

import cl.comprasegura.api.repository.UsuarioRepository;
import cl.comprasegura.api.security.JwtAuthFilter;
import cl.comprasegura.api.security.JwtService;
import cl.comprasegura.api.security.RestSecurityHandlers;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtService jwtService,
                                           UsuarioRepository usuarioRepository,
                                           RestSecurityHandlers handlers) throws Exception {
        // Se crea aqui (no como bean) para que solo corra dentro de la cadena de seguridad
        JwtAuthFilter jwtFilter = new JwtAuthFilter(jwtService, usuarioRepository);

        http
                // API stateless con token en cabecera: no hay cookies, por eso no aplica CSRF
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(handlers)
                        .accessDeniedHandler(handlers))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/health").permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/auth/login",
                                "/api/auth/registro-proveedor",
                                "/api/auth/registro-cliente").permitAll()
                        // Catalogo publico (solo lectura)
                        .requestMatchers(HttpMethod.GET,
                                "/api/productos", "/api/productos/*",
                                "/api/categorias", "/api/proveedores", "/api/regiones").permitAll()
                        // Crear / editar / eliminar productos: proveedores y administradores
                        .requestMatchers("/api/productos/**").hasAnyRole("ADMIN", "PROVEEDOR")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // Carrito, pedidos, /api/auth/me, etc.: cualquier usuario autenticado
                        .anyRequest().authenticated())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * La autenticacion se hace a mano en AuthService (login) y con JWT (resto de las peticiones).
     * Este bean vacio evita que Spring Boot cree un usuario "user" con clave aleatoria en los logs.
     */
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            throw new UsernameNotFoundException("La autenticacion es solo por JWT.");
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins}") String origenes) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.stream(origenes.split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/api/**", config);
        return fuente;
    }
}
