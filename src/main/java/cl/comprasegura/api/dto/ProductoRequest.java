package cl.comprasegura.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** "rut" solo lo usa el ADMIN para indicar de que proveedor es el producto; un proveedor usa el suyo. */
public record ProductoRequest(
        @NotBlank(message = "Ingrese el nombre.")
        @Size(min = 2, max = 150, message = "Debe tener entre 2 y 150 caracteres.") String nombre,

        @NotBlank(message = "Seleccione una categoria.") String categoria,

        @NotNull(message = "Ingrese el precio.")
        @Min(value = 1, message = "El precio debe ser mayor a 0.")
        @Max(value = 100_000_000, message = "El precio es demasiado alto.") Integer precio,

        @NotNull(message = "Ingrese el stock.")
        @Min(value = 0, message = "El stock no puede ser negativo.")
        @Max(value = 10_000_000, message = "El stock es demasiado alto.") Integer stock,

        @Size(max = 255, message = "No puede superar los 255 caracteres.") String imagen,

        String rut) {
}
