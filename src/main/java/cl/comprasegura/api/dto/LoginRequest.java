package cl.comprasegura.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @Schema(example = "admin@comprasegura.cl") @NotBlank(message = "Ingrese un correo.") @Size(max = 100) String correo,
        @Schema(example = "Admin1234") @NotBlank(message = "Ingrese una contrasena.") @Size(max = 100) String clave) {
}
