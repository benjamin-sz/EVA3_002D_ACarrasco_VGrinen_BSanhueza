package cl.comprasegura.api.controller;

import cl.comprasegura.api.dto.ProductoRequest;
import cl.comprasegura.api.dto.ProductoResponse;
import cl.comprasegura.api.web.UsuarioActual;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.service.ProductoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    /** Publico. Filtros opcionales: ?categoria=CAT001 y/o ?rut=761234560 */
    @GetMapping
    public List<ProductoResponse> listar(@RequestParam(required = false) String categoria,
                                         @RequestParam(required = false) String rut) {
        return productoService.listar(categoria, rut);
    }

    /** Publico. Detalle de un producto (DetalleProducto.jsx). */
    @GetMapping("/{codigo}")
    public ProductoResponse obtener(@PathVariable String codigo) {
        return productoService.obtener(codigo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest req,
                                  UsuarioActual usuario) {
        usuario.exigirRol(Rol.ADMIN, Rol.PROVEEDOR);
        return productoService.crear(req, usuario);
    }

    @PutMapping("/{codigo}")
    public ProductoResponse actualizar(@PathVariable String codigo, @Valid @RequestBody ProductoRequest req,
                                       UsuarioActual usuario) {
        usuario.exigirRol(Rol.ADMIN, Rol.PROVEEDOR);
        return productoService.actualizar(codigo, req, usuario);
    }

    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String codigo, UsuarioActual usuario) {
        usuario.exigirRol(Rol.ADMIN, Rol.PROVEEDOR);
        productoService.eliminar(codigo, usuario);
    }
}
