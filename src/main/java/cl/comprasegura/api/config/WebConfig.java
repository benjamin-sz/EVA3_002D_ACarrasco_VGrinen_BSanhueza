package cl.comprasegura.api.config;

import cl.comprasegura.api.web.UsuarioActual;
import cl.comprasegura.api.web.UsuarioActualResolver;
import java.util.List;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuracion web del backend. No maneja CORS: eso lo hace el gateway,
 * que es el unico punto de entrada que ve el navegador.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    static {
        // Swagger no debe mostrar el usuario inyectado como si fuera un parametro de la peticion
        // (el token se ingresa con el boton Authorize, ver OpenApiConfig)
        SpringDocUtils.getConfig().addRequestWrapperToIgnore(UsuarioActual.class);
    }

    private final UsuarioActualResolver usuarioActualResolver;

    public WebConfig(UsuarioActualResolver usuarioActualResolver) {
        this.usuarioActualResolver = usuarioActualResolver;
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(usuarioActualResolver);
    }

    /** Solo para cifrar/comparar contrasenas con BCrypt (spring-security-crypto). */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
