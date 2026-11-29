package cl.comprasegura.api.web;

import cl.comprasegura.api.exception.ApiException;
import cl.comprasegura.api.model.EstadoCuenta;
import cl.comprasegura.api.repository.UsuarioRepository;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Entrega a los controladores el {@link UsuarioActual} que corresponde a la cabecera
 * {@code X-Usuario-Id}. El usuario se lee de la BD en cada peticion, asi que una cuenta
 * rechazada o inexistente se bloquea de inmediato. Si falta la cabecera responde 401.
 */
@Component
public class UsuarioActualResolver implements HandlerMethodArgumentResolver {

    public static final String CABECERA = "X-Usuario-Id";

    private final UsuarioRepository usuarioRepository;

    public UsuarioActualResolver(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public boolean supportsParameter(MethodParameter parametro) {
        return UsuarioActual.class.equals(parametro.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parametro, ModelAndViewContainer contenedor,
                                  NativeWebRequest peticion, WebDataBinderFactory binder) {
        String valor = peticion.getHeader(CABECERA);
        if (valor == null || valor.isBlank()) {
            throw sinSesion();
        }
        long id;
        try {
            id = Long.parseLong(valor.trim());
        } catch (NumberFormatException e) {
            throw sinSesion();
        }
        return usuarioRepository.findById(id)
                .filter(u -> u.getEstado() == EstadoCuenta.APROBADA)
                .map(UsuarioActual::new)
                .orElseThrow(UsuarioActualResolver::sinSesion);
    }

    private static ApiException sinSesion() {
        return ApiException.unauthorized("Debe iniciar sesion para acceder a este recurso.");
    }
}
