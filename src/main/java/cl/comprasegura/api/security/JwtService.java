package cl.comprasegura.api.security;

import cl.comprasegura.api.config.JwtProperties;
import cl.comprasegura.api.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

/** Genera y valida los tokens JWT (firmados con HMAC). */
@Service
public class JwtService {

    private final SecretKey clave;
    private final long expiracionMinutos;

    public JwtService(JwtProperties props) {
        byte[] bytes;
        try {
            bytes = Decoders.BASE64.decode(props.secret());
        } catch (RuntimeException e) {
            throw new IllegalStateException(
                    "JWT_SECRET debe estar en Base64. Generelo con: openssl rand -base64 48", e);
        }
        if (bytes.length < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET es muy corto: se requieren al menos 32 bytes (256 bits) en Base64.");
        }
        this.clave = Keys.hmacShaKeyFor(bytes);
        this.expiracionMinutos = props.expirationMinutes();
    }

    public String generar(Usuario usuario) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(usuario.getId()))
                .claim("correo", usuario.getCorreo())
                .claim("rol", usuario.getRol().name())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(expiracionMinutos, ChronoUnit.MINUTES)))
                .signWith(clave)
                .compact();
    }

    public long getExpiracionMinutos() {
        return expiracionMinutos;
    }

    /** Devuelve el id del usuario si el token es valido y no ha expirado; vacio en cualquier otro caso. */
    public Optional<Long> obtenerIdUsuario(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(clave).build()
                    .parseSignedClaims(token).getPayload();
            return Optional.of(Long.parseLong(claims.getSubject()));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
