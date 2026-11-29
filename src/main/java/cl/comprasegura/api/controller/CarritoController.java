package cl.comprasegura.api.controller;

import cl.comprasegura.api.dto.CantidadRequest;
import cl.comprasegura.api.dto.CarritoItemRequest;
import cl.comprasegura.api.dto.CarritoResponse;
import cl.comprasegura.api.security.UsuarioDetails;
import cl.comprasegura.api.service.CarritoService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Todas las rutas requieren token. Cada usuario solo ve y modifica su propio carrito. */
@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping
    public CarritoResponse obtener(@AuthenticationPrincipal UsuarioDetails usuario) {
        return carritoService.obtener(usuario.getId());
    }

    @PostMapping("/items")
    public CarritoResponse agregar(@Valid @RequestBody CarritoItemRequest req,
                                   @AuthenticationPrincipal UsuarioDetails usuario) {
        return carritoService.agregar(usuario.getId(), req.codigo());
    }

    @PutMapping("/items/{codigo}")
    public CarritoResponse cambiarCantidad(@PathVariable String codigo,
                                           @Valid @RequestBody CantidadRequest req,
                                           @AuthenticationPrincipal UsuarioDetails usuario) {
        return carritoService.cambiarCantidad(usuario.getId(), codigo, req.cantidad());
    }

    @DeleteMapping("/items/{codigo}")
    public CarritoResponse quitar(@PathVariable String codigo, @AuthenticationPrincipal UsuarioDetails usuario) {
        return carritoService.quitar(usuario.getId(), codigo);
    }

    @DeleteMapping
    public CarritoResponse vaciar(@AuthenticationPrincipal UsuarioDetails usuario) {
        return carritoService.vaciar(usuario.getId());
    }
}
