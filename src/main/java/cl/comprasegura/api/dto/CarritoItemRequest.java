package cl.comprasegura.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CarritoItemRequest(@NotBlank(message = "Indique el codigo del producto.") String codigo) {
}
