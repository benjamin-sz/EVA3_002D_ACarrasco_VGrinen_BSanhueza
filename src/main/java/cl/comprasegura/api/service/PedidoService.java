package cl.comprasegura.api.service;

import cl.comprasegura.api.dto.PedidoResponse;
import cl.comprasegura.api.exception.ApiException;
import cl.comprasegura.api.model.CarritoItem;
import cl.comprasegura.api.model.Pedido;
import cl.comprasegura.api.model.PedidoItem;
import cl.comprasegura.api.model.Producto;
import cl.comprasegura.api.repository.CarritoItemRepository;
import cl.comprasegura.api.repository.PedidoRepository;
import cl.comprasegura.api.repository.ProductoRepository;
import cl.comprasegura.api.repository.UsuarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final CarritoItemRepository carritoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(PedidoRepository pedidoRepository, CarritoItemRepository carritoRepository,
                         ProductoRepository productoRepository, UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.carritoRepository = carritoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Boton "Pagar": convierte el carrito en un pedido, descuenta el stock y vacia el carrito.
     * Todo ocurre en una sola transaccion: si algun producto ya no tiene stock suficiente
     * se revierte completo y no se descuenta nada.
     */
    @Transactional
    public PedidoResponse confirmar(Long usuarioId) {
        List<CarritoItem> lineas = carritoRepository.findByUsuarioIdOrderByIdAsc(usuarioId);
        if (lineas.isEmpty()) {
            throw ApiException.badRequest("El carrito esta vacio.");
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuarioRepository.getReferenceById(usuarioId));

        long total = 0;
        for (CarritoItem linea : lineas) {
            Producto p = linea.getProducto();

            if (productoRepository.descontarStock(p.getCodigo(), linea.getCantidad()) == 0) {
                throw ApiException.conflict("Stock insuficiente para \"" + p.getNombre() + "\".");
            }

            PedidoItem item = new PedidoItem();
            item.setCodigoProducto(p.getCodigo());
            item.setNombreProducto(p.getNombre());
            item.setPrecioUnitario(p.getPrecio());
            item.setCantidad(linea.getCantidad());
            pedido.agregarItem(item);

            total += (long) p.getPrecio() * linea.getCantidad();
        }
        pedido.setTotal(total);

        Pedido guardado = pedidoRepository.save(pedido);
        carritoRepository.deleteByUsuarioId(usuarioId);
        return PedidoResponse.de(guardado);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(Long usuarioId) {
        return pedidoRepository.findByUsuarioIdOrderByFechaDesc(usuarioId).stream()
                .map(PedidoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long pedidoId, Long usuarioId) {
        return pedidoRepository.findByIdAndUsuarioId(pedidoId, usuarioId)
                .map(PedidoResponse::de)
                .orElseThrow(() -> ApiException.notFound("El pedido no existe."));
    }
}
