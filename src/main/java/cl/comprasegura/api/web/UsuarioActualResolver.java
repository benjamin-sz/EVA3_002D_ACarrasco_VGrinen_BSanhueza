package cl.comprasegura.api.web;

import cl.comprasegura.api.exception.ApiException;
import cl.comprasegura.api.model.EstadoCuenta;
import cl.comprasegura.api.repository.UsuarioRepository;
import cl.comprasegura.api.security.JwtService;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Entrega a los controladores el {@link UsuarioActual} que corresponde al token JWT de la cabecera
 * {@code Authorization: Bearer <token>}. Responde 401 si falta el token, si la firma no es valida
 * o si expiro. Ademas el usuario se lee de la BD en cada peticion, asi que una cuenta rechazada
 * o eliminada pierde el acceso de inmediato aunque su token siga vigente.
 */
@Component
public class UsuarioActualResolver implements HandlerMethodArgumentResolver {

    private static final String PREFIJO = "Bearer ";

    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    public UsuarioActualResolver(UsuarioRepository usuarioRepository, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
    }

    @Override
    public boolean supportsParameter(MethodParameter parametro) {
        return UsuarioActual.class.equals(parametro.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parametro, ModelAndViewContainer contenedor,
                                  NativeWebRequest peticion, WebDataBinderFactory binder) {
        String cabecera = peticion.getHeader(HttpHeaders.AUTHORIZATION);
        if (cabecera == null || !cabecera.regionMatches(true, 0, PREFIJO, 0, PREFIJO.length())) {
            throw ApiException.unauthorized("Debe iniciar sesion para acceder a este recurso.");
        }
        String token = cabecera.substring(PREFIJO.length()).trim();

        Long id = jwtService.validar(token).orElseThrow(UsuarioActualResolver::sesionInvalida);

        return usuarioRepository.findById(id)
                .filter(u -> u.getEstado() == EstadoCuenta.APROBADA)
                .map(UsuarioActual::new)
                .orElseThrow(UsuarioActualResolver::sesionInvalida);
    }

    private static ApiException sesionInvalida() {
        return ApiException.unauthorized("La sesion no es valida o expiro. Inicie sesion nuevamente.");
    }
}
