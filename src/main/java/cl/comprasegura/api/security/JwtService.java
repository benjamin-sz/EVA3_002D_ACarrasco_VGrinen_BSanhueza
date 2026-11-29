package cl.comprasegura.api.security;

import cl.comprasegura.api.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Genera y valida los tokens JWT de sesion (firmados con HS256).
 * <p>
 * El token guarda el id del usuario en "sub" y su rol en "rol" (solo informativo: los permisos
 * se siguen calculando con los datos de la BD en cada peticion, asi que un cambio de estado
 * o de rol se aplica de inmediato aunque el token siga vigente).
 */
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    /** HS256 exige una clave de al menos 256 bits. */
    static final int LARGO_MINIMO_CLAVE = 32;

    private final SecretKey clave;
    private final Duration duracion;

    public JwtService(@Value("${app.jwt.secret:}") String secreto,
                      @Value("${app.jwt.expiracion-minutos:120}") long minutos) {
        if (secreto == null || secreto.isBlank()) {
            log.warn("JWT_SECRET no esta definida: se genero una clave temporal. "
                    + "Los tokens dejaran de ser validos cada vez que se reinicie la API.");
            this.clave = Jwts.SIG.HS256.key().build();
        } else {
            byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
            if (bytes.length < LARGO_MINIMO_CLAVE) {
                throw new IllegalStateException(
                        "JWT_SECRET debe tener al menos " + LARGO_MINIMO_CLAVE + " caracteres.");
            }
            // Se fija HmacSHA256 para que la clave siempre corresponda a HS256, sin importar su largo
            this.clave = new SecretKeySpec(bytes, "HmacSHA256");
        }
        if (minutos < 1) {
            throw new IllegalStateException("app.jwt.expiracion-minutos debe ser mayor a 0.");
        }
        this.duracion = Duration.ofMinutes(minutos);
    }

    /** Crea un token para el usuario que acaba de iniciar sesion. */
    public String generar(Usuario usuario) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(usuario.getId()))
                .claim("rol", usuario.getRol().name())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(duracion)))
                .signWith(clave, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Devuelve el id del usuario si el token tiene firma valida y no ha expirado.
     * Cualquier problema (alterado, expirado, mal formado, firmado con otra clave) da vacio.
     */
    public Optional<Long> validar(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(clave)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return Optional.of(Long.parseLong(claims.getSubject()));
        } catch (JwtException | IllegalArgumentException e) {
            // IllegalArgumentException incluye NumberFormatException (sub ausente o no numerico)
            return Optional.empty();
        }
    }

    /** Segundos de vigencia de cada token (se informa al frontend en el login). */
    public long getDuracionSegundos() {
        return duracion.toSeconds();
    }
}
