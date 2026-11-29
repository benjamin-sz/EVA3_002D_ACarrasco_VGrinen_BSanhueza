package cl.comprasegura.api.dto;

import java.util.List;

/** cantidadTotal es el numero que muestra la insignia del Header (suma de cantidades). */
public record CarritoResponse(List<Item> items, int cantidadTotal, long total) {

    public record Item(String codigo, String nombre, String imagen, int precio, int cantidad,
                       int stock, long subtotal) {
    }
}
