package cl.comprasegura.api.controller;

import cl.comprasegura.api.dto.PedidoResponse;
import cl.comprasegura.api.security.UsuarioDetails;
import cl.comprasegura.api.service.PedidoService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    /** Boton "Pagar" del carrito: genera el pedido con el contenido actual del carrito. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse confirmar(@AuthenticationPrincipal UsuarioDetails usuario) {
        return pedidoService.confirmar(usuario.getId());
    }

    @GetMapping
    public List<PedidoResponse> listar(@AuthenticationPrincipal UsuarioDetails usuario) {
        return pedidoService.listar(usuario.getId());
    }

    @GetMapping("/{id}")
    public PedidoResponse obtener(@PathVariable Long id, @AuthenticationPrincipal UsuarioDetails usuario) {
        return pedidoService.obtener(id, usuario.getId());
    }
}
