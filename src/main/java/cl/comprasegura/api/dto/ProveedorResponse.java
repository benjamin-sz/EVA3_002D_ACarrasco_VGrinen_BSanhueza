package cl.comprasegura.api.dto;

import cl.comprasegura.api.model.Proveedor;

public record ProveedorResponse(String rut, String nombre, String categoria) {

    public static ProveedorResponse de(Proveedor p) {
        return new ProveedorResponse(p.getRut(), p.getNombre(), p.getCategoria().getCodigo());
    }
}
