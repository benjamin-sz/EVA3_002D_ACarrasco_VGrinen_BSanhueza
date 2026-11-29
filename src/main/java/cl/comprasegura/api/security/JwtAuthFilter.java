package cl.comprasegura.api.security;

import cl.comprasegura.api.model.EstadoCuenta;
import cl.comprasegura.api.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Lee "Authorization: Bearer <token>", valida el JWT y deja al usuario autenticado en el contexto.
 * Si el token falta o es invalido la peticion sigue como anonima y Spring Security decide
 * (rutas publicas pasan, rutas protegidas responden 401).
 *
 * El usuario se vuelve a leer de la BD en cada peticion para que un cambio de estado
 * (por ejemplo una cuenta rechazada) surta efecto de inmediato, sin esperar a que el token expire.
 *
 * IMPORTANTE: no es un bean (sin @Component) a proposito. SecurityConfig lo crea y lo inserta solo en la
 * cadena de seguridad; si fuera un bean, Spring Boot lo registraria tambien como filtro de servlet y la
 * autenticacion se perderia.
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String PREFIJO = "Bearer ";

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthFilter(JwtService jwtService, UsuarioRepository usuarioRepository) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String cabecera = request.getHeader("Authorization");

        if (cabecera != null && cabecera.startsWith(PREFIJO)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            jwtService.obtenerIdUsuario(cabecera.substring(PREFIJO.length()).trim())
                    .flatMap(usuarioRepository::findById)
                    .filter(u -> u.getEstado() == EstadoCuenta.APROBADA)
                    .ifPresent(u -> {
                        UsuarioDetails detalles = new UsuarioDetails(u);
                        var auth = new UsernamePasswordAuthenticationToken(
                                detalles, null, detalles.getAuthorities());
                        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    });
        }

        chain.doFilter(request, response);
    }
}
