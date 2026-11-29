package cl.comprasegura.api.dto;

import cl.comprasegura.api.model.Pedido;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(Long id, LocalDateTime fecha, long total, List<Item> items) {

    public record Item(String codigo, String nombre, int precioUnitario, int cantidad, long subtotal) {
    }

    public static PedidoResponse de(Pedido p) {
        List<Item> items = p.getItems().stream()
                .map(i -> new Item(i.getCodigoProducto(), i.getNombreProducto(), i.getPrecioUnitario(),
                        i.getCantidad(), (long) i.getPrecioUnitario() * i.getCantidad()))
                .toList();
        return new PedidoResponse(p.getId(), p.getFecha(), p.getTotal(), items);
    }
}
