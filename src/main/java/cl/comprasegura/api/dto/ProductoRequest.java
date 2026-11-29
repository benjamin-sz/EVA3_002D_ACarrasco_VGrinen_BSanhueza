package cl.comprasegura.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** "rut" solo lo usa el ADMIN para indicar de que proveedor es el producto; un proveedor usa el suyo. */
public record ProductoRequest(
        @Schema(example = "Martillo carpintero 16 oz")
        @NotBlank(message = "Ingrese el nombre.")
        @Size(min = 2, max = 150, message = "Debe tener entre 2 y 150 caracteres.") String nombre,

        @Schema(example = "CAT002") @NotBlank(message = "Seleccione una categoria.") String categoria,

        @Schema(example = "12990")
        @NotNull(message = "Ingrese el precio.")
        @Min(value = 1, message = "El precio debe ser mayor a 0.")
        @Max(value = 100_000_000, message = "El precio es demasiado alto.") Integer precio,

        @Schema(example = "25")
        @NotNull(message = "Ingrese el stock.")
        @Min(value = 0, message = "El stock no puede ser negativo.")
        @Max(value = 10_000_000, message = "El stock es demasiado alto.") Integer stock,

        @Schema(example = "/img/prod-martillo.jpg")
        @Size(max = 255, message = "No puede superar los 255 caracteres.") String imagen,

        @Schema(example = "772345674", description = "Solo para ADMIN: RUT del proveedor dueno del producto. "
                + "Un PROVEEDOR debe omitirlo o enviar su propio RUT.")
        String rut) {
}
