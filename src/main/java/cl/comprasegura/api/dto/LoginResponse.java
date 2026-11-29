package cl.comprasegura.api.dto;

/**
 * Respuesta del login. El frontend guarda "token" y lo envia en cada peticion como
 * {@code Authorization: Bearer <token>}. "expiraEn" son los segundos de vigencia del token.
 */
public record LoginResponse(String token, String tipo, long expiraEn, UsuarioResponse usuario) {

    public static LoginResponse bearer(String token, long expiraEn, UsuarioResponse usuario) {
        return new LoginResponse(token, "Bearer", expiraEn, usuario);
    }
}
