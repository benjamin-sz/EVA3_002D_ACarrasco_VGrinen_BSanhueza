package cl.comprasegura.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Ingrese un correo.") @Size(max = 100) String correo,
        @NotBlank(message = "Ingrese una contrasena.") @Size(max = 100) String clave) {
}
