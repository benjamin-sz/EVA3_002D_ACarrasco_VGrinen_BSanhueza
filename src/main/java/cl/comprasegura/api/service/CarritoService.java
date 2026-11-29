package cl.comprasegura.api.service;

import cl.comprasegura.api.dto.CarritoResponse;
import cl.comprasegura.api.exception.ApiException;
import cl.comprasegura.api.model.CarritoItem;
import cl.comprasegura.api.model.Producto;
import cl.comprasegura.api.repository.CarritoItemRepository;
import cl.comprasegura.api.repository.ProductoRepository;
import cl.comprasegura.api.repository.UsuarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Carrito por usuario guardado en BD (reemplaza a carrito.js / localStorage). */
@Service
@Transactional
public class CarritoService {

    private final CarritoItemRepository carritoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public CarritoService(CarritoItemRepository carritoRepository, ProductoRepository productoRepository,
                          UsuarioRepository usuarioRepository) {
        this.carritoRepository = carritoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public CarritoResponse obtener(Long usuarioId) {
        List<CarritoResponse.Item> items = carritoRepository.findByUsuarioIdOrderByIdAsc(usuarioId).stream()
                .map(ci -> {
                    Producto p = ci.getProducto();
                    return new CarritoResponse.Item(p.getCodigo(), p.getNombre(), p.getImagen(),
                            p.getPrecio(), ci.getCantidad(), p.getStock(),
                            (long) p.getPrecio() * ci.getCantidad());
                })
                .toList();

        int cantidadTotal = items.stream().mapToInt(CarritoResponse.Item::cantidad).sum();
        long total = items.stream().mapToLong(CarritoResponse.Item::subtotal).sum();
        return new CarritoResponse(items, cantidadTotal, total);
    }

    /** Suma 1 unidad (como agregarAlCarrito). A diferencia del frontend, aqui tambien se respeta el stock. */
    public CarritoResponse agregar(Long usuarioId, String codigo) {
        Producto producto = productoRepository.findById(codigo)
                .orElseThrow(() -> ApiException.notFound("El producto solicitado no existe."));

        if (producto.getStock() < 1) {
            throw ApiException.conflict("Sin stock disponible.");
        }

        CarritoItem item = carritoRepository.findByUsuarioIdAndProductoCodigo(usuarioId, codigo).orElse(null);
        if (item == null) {
            item = new CarritoItem();
            item.setUsuario(usuarioRepository.getReferenceById(usuarioId));
            item.setProducto(producto);
            item.setCantidad(1);
        } else {
            if (item.getCantidad() + 1 > producto.getStock()) {
                throw ApiException.conflict("No hay mas unidades disponibles de este producto.");
            }
            item.setCantidad(item.getCantidad() + 1);
        }
        carritoRepository.save(item);
        return obtener(usuarioId);
    }

    /** La cantidad nunca baja de 1 ni supera el stock (misma regla de cambiarCantidad del frontend). */
    public CarritoResponse cambiarCantidad(Long usuarioId, String codigo, int cantidad) {
        CarritoItem item = carritoRepository.findByUsuarioIdAndProductoCodigo(usuarioId, codigo)
                .orElseThrow(() -> ApiException.notFound("El producto no esta en el carrito."));

        int stock = item.getProducto().getStock();
        if (stock < 1) {
            throw ApiException.conflict("Sin stock disponible.");
        }
        item.setCantidad(Math.min(Math.max(cantidad, 1), stock));
        carritoRepository.save(item);
        return obtener(usuarioId);
    }

    public CarritoResponse quitar(Long usuarioId, String codigo) {
        carritoRepository.deleteByUsuarioIdAndProductoCodigo(usuarioId, codigo);
        return obtener(usuarioId);
    }

    public CarritoResponse vaciar(Long usuarioId) {
        carritoRepository.deleteByUsuarioId(usuarioId);
        return obtener(usuarioId);
    }
}
