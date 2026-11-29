package cl.comprasegura.api.config;

import cl.comprasegura.api.web.UsuarioActual;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.util.Arrays;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Documentacion Swagger. Agrega el boton "Authorize" (esquema Bearer JWT) y marca con candado
 * solo las rutas que piden sesion, es decir, las que reciben un {@link UsuarioActual}.
 */
@Configuration
public class OpenApiConfig {

    public static final String ESQUEMA_JWT = "bearerAuth";

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API CompraSegura")
                        .version("1.0.0")
                        .description("Para probar las rutas con candado: ejecute POST /api/auth/login, copie el "
                                + "valor de \"token\", presione Authorize y peguelo (sin la palabra Bearer)."))
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Token entregado por POST /api/auth/login")));
    }

    @Bean
    public OperationCustomizer candadoEnRutasConSesion() {
        return (operacion, metodo) -> {
            boolean requiereSesion = Arrays.stream(metodo.getMethodParameters())
                    .anyMatch(p -> UsuarioActual.class.equals(p.getParameterType()));
            if (requiereSesion) {
                operacion.addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT));
            }
            return operacion;
        };
    }
}
