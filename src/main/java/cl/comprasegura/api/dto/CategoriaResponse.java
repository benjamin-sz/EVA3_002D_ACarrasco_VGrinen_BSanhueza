package cl.comprasegura.api.dto;

import cl.comprasegura.api.model.Categoria;

public record CategoriaResponse(String codigo, String nombre) {

    public static CategoriaResponse de(Categoria c) {
        return new CategoriaResponse(c.getCodigo(), c.getNombre());
    }
}
