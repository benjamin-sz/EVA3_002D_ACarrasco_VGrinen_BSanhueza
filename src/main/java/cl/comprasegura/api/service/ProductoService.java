package cl.comprasegura.api.service;

import cl.comprasegura.api.dto.ProductoRequest;
import cl.comprasegura.api.dto.ProductoResponse;
import cl.comprasegura.api.exception.ApiException;
import cl.comprasegura.api.model.Categoria;
import cl.comprasegura.api.model.Producto;
import cl.comprasegura.api.model.Proveedor;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.repository.CarritoItemRepository;
import cl.comprasegura.api.repository.CategoriaRepository;
import cl.comprasegura.api.repository.ProductoRepository;
import cl.comprasegura.api.repository.ProveedorRepository;
import cl.comprasegura.api.security.UsuarioDetails;
import cl.comprasegura.api.validation.RutUtil;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** CRUD del catalogo (equivale a crear/actualizar/eliminarProducto de productos.js). */
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProveedorRepository proveedorRepository;
    private final CarritoItemRepository carritoRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository,
                           ProveedorRepository proveedorRepository, CarritoItemRepository carritoRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.proveedorRepository = proveedorRepository;
        this.carritoRepository = carritoRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String categoria, String rut) {
        String cat = (categoria == null || categoria.isBlank()) ? null : categoria.trim();
        String rutNorm = (rut == null || rut.isBlank()) ? null : RutUtil.normalizar(rut);

        List<Producto> encontrados;
        if (cat != null && rutNorm != null) {
            encontrados = productoRepository.findByCategoriaCodigoAndProveedorRutOrderByCodigo(cat, rutNorm);
        } else if (cat != null) {
            encontrados = productoRepository.findByCategoriaCodigoOrderByCodigo(cat);
        } else if (rutNorm != null) {
            encontrados = productoRepository.findByProveedorRutOrderByCodigo(rutNorm);
        } else {
            encontrados = productoRepository.findAll(Sort.by("codigo"));
        }
        return encontrados.stream().map(ProductoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(String codigo) {
        return ProductoResponse.de(buscar(codigo));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest req, UsuarioDetails usuario) {
        Proveedor proveedor = resolverProveedor(req.rut(), usuario);
        Producto producto = new Producto();
        producto.setCodigo(siguienteCodigo());
        aplicar(producto, req, proveedor);
        return ProductoResponse.de(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(String codigo, ProductoRequest req, UsuarioDetails usuario) {
        Producto producto = buscar(codigo);
        verificarDuenio(producto, usuario);

        // Solo el admin puede reasignar el producto a otro proveedor
        Proveedor proveedor = (usuario.getRol() == Rol.ADMIN && req.rut() != null && !req.rut().isBlank())
                ? resolverProveedor(req.rut(), usuario)
                : producto.getProveedor();

        aplicar(producto, req, proveedor);
        return ProductoResponse.de(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(String codigo, UsuarioDetails usuario) {
        Producto producto = buscar(codigo);
        verificarDuenio(producto, usuario);
        carritoRepository.deleteByProductoCodigo(codigo);
        productoRepository.delete(producto);
    }

    // ---------------------------------------------------------------- auxiliares

    private Producto buscar(String codigo) {
        return productoRepository.findById(codigo)
                .orElseThrow(() -> ApiException.notFound("El producto solicitado no existe."));
    }

    private void verificarDuenio(Producto producto, UsuarioDetails usuario) {
        if (usuario.getRol() == Rol.ADMIN) {
            return;
        }
        if (usuario.getRutProveedor() == null
                || !usuario.getRutProveedor().equals(producto.getProveedor().getRut())) {
            throw ApiException.forbidden("No puede modificar productos de otro proveedor.");
        }
    }

    /** Admin: indica el proveedor en la solicitud. Proveedor: siempre el suyo. */
    private Proveedor resolverProveedor(String rutSolicitado, UsuarioDetails usuario) {
        String rut;
        if (usuario.getRol() == Rol.ADMIN) {
            if (rutSolicitado == null || rutSolicitado.isBlank()) {
                throw ApiException.badRequest("Indique el RUT del proveedor del producto.");
            }
            rut = RutUtil.normalizar(rutSolicitado);
        } else {
            rut = usuario.getRutProveedor();
            if (rut == null) {
                throw ApiException.forbidden("Su cuenta no esta asociada a un proveedor.");
            }
            if (rutSolicitado != null && !rutSolicitado.isBlank()
                    && !RutUtil.normalizar(rutSolicitado).equals(rut)) {
                throw ApiException.forbidden("No puede crear productos para otro proveedor.");
            }
        }
        return proveedorRepository.findById(rut)
                .orElseThrow(() -> ApiException.badRequest("El proveedor indicado no existe."));
    }

    private void aplicar(Producto producto, ProductoRequest req, Proveedor proveedor) {
        Categoria categoria = categoriaRepository.findById(req.categoria())
                .orElseThrow(() -> ApiException.badRequest("La categoria seleccionada no existe."));
        producto.setNombre(req.nombre().trim());
        producto.setCategoria(categoria);
        producto.setProveedor(proveedor);
        producto.setPrecio(req.precio());
        producto.setStock(req.stock());
        producto.setImagen(req.imagen() == null || req.imagen().isBlank() ? null : req.imagen().trim());
    }

    /** P001, P002, ... el siguiente numero libre. */
    private String siguienteCodigo() {
        int max = productoRepository.todosLosCodigos().stream()
                .map(c -> c.replaceAll("\\D", ""))
                .filter(s -> !s.isEmpty() && s.length() <= 9)
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);
        return String.format("P%03d", max + 1);
    }
}
