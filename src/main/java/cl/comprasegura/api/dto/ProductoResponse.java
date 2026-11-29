package cl.comprasegura.api.dto;

import cl.comprasegura.api.model.Producto;

/**
 * Los campos codigo, nombre, categoria, precio, stock, rut e imagen son los mismos que usa el
 * frontend en productos.js; nombreCategoria y nombreProveedor evitan tener que buscarlos aparte.
 */
public record ProductoResponse(String codigo, String nombre, String categoria, String nombreCategoria,
                               Integer precio, Integer stock, String rut, String nombreProveedor,
                               String imagen) {

    public static ProductoResponse de(Producto p) {
        return new ProductoResponse(p.getCodigo(), p.getNombre(),
                p.getCategoria().getCodigo(), p.getCategoria().getNombre(),
                p.getPrecio(), p.getStock(),
                p.getProveedor().getRut(), p.getProveedor().getNombre(),
                p.getImagen());
    }
}
