package cl.comprasegura.api.dto;

import cl.comprasegura.api.validation.RutValido;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Mismos campos y reglas que el formulario Registro.jsx (repetirClave se valida solo en el frontend). */
public record RegistroProveedorRequest(
        @NotBlank(message = "Ingrese el RUT.") @RutValido String rut,

        @NotBlank(message = "Ingrese el nombre o razon social.")
        @Size(min = 2, max = 100, message = "Debe tener entre 2 y 100 caracteres.")
        @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñÜü0-9 .]+$", message = "No se permiten simbolos.")
        String nombre,

        @NotBlank(message = "Ingrese un correo.")
        @Size(max = 100, message = "No puede superar los 100 caracteres.")
        @Pattern(regexp = Reglas.CORREO, message = "El correo no es valido, por ejemplo contacto@empresa.cl.")
        String correo,

        @NotBlank(message = "Ingrese un telefono.")
        @Pattern(regexp = Reglas.TELEFONO, message = "Deben ser 9 digitos empezando en 9.")
        String telefono,

        @NotBlank(message = "Seleccione una categoria.") String categoria,

        @NotNull(message = "Ingrese los dias de entrega.")
        @Min(value = 1, message = "Debe estar entre 1 y 60 dias.")
        @Max(value = 60, message = "Debe estar entre 1 y 60 dias.")
        Integer dias,

        @NotBlank(message = "Seleccione una region.") String region,
        @NotBlank(message = "Seleccione una comuna.") String comuna,

        @NotBlank(message = "Ingrese la direccion.")
        @Size(max = 300, message = "No puede superar los 300 caracteres.")
        String direccion,

        @NotBlank(message = "Ingrese una contrasena.")
        @Pattern(regexp = Reglas.CLAVE,
                message = "Debe tener entre 8 y 10 caracteres, con mayuscula, minuscula y numero.")
        String clave) {
}
