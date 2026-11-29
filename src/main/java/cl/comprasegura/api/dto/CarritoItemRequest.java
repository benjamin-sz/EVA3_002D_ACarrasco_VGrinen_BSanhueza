package cl.comprasegura.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record CarritoItemRequest(@Schema(example = "P001") @NotBlank(message = "Indique el codigo del producto.") String codigo) {
}
