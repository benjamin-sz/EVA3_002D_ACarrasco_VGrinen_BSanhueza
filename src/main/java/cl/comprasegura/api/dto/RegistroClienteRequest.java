package cl.comprasegura.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroClienteRequest(
        @Schema(example = "Constructora Demo")
        @NotBlank(message = "Ingrese el nombre.")
        @Size(min = 2, max = 100, message = "Debe tener entre 2 y 100 caracteres.")
        @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñÜü0-9 .]+$", message = "No se permiten simbolos.")
        String nombre,

        @Schema(example = "compras@constructorademo.cl")
        @NotBlank(message = "Ingrese un correo.")
        @Size(max = 100, message = "No puede superar los 100 caracteres.")
        @Pattern(regexp = Reglas.CORREO, message = "El correo no es valido, por ejemplo contacto@empresa.cl.")
        String correo,

        @Schema(example = "Cliente123")
        @NotBlank(message = "Ingrese una contrasena.")
        @Pattern(regexp = Reglas.CLAVE,
                message = "Debe tener entre 8 y 10 caracteres, con mayuscula, minuscula y numero.")
        String clave) {
}
