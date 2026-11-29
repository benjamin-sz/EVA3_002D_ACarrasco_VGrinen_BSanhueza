package cl.comprasegura.api.dto;

public record AuthResponse(String token, String tipo, long expiraEnMinutos, UsuarioResponse usuario) {
}
