package cl.comprasegura.api.dto;

import java.util.List;

public record RegionResponse(String nombre, List<String> comunas) {
}
