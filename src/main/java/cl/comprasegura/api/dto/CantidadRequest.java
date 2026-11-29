package cl.comprasegura.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CantidadRequest(@Schema(example = "2") @NotNull(message = "Indique la cantidad.") Integer cantidad) {
}
