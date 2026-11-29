package cl.comprasegura.api.dto;

import jakarta.validation.constraints.NotNull;

public record CantidadRequest(@NotNull(message = "Indique la cantidad.") Integer cantidad) {
}
