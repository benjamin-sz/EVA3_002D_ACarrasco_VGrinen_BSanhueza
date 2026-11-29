package cl.comprasegura.api.controller;

import cl.comprasegura.api.dto.AuthResponse;
import cl.comprasegura.api.dto.LoginRequest;
import cl.comprasegura.api.dto.RegistroClienteRequest;
import cl.comprasegura.api.dto.RegistroProveedorRequest;
import cl.comprasegura.api.dto.RegistroResponse;
import cl.comprasegura.api.dto.UsuarioResponse;
import cl.comprasegura.api.security.UsuarioDetails;
import cl.comprasegura.api.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    /** Formulario Registro.jsx: la cuenta queda PENDIENTE hasta que el administrador la apruebe. */
    @PostMapping("/registro-proveedor")
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroResponse registrarProveedor(@Valid @RequestBody RegistroProveedorRequest req) {
        return authService.registrarProveedor(req);
    }

    @PostMapping("/registro-cliente")
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroResponse registrarCliente(@Valid @RequestBody RegistroClienteRequest req) {
        return authService.registrarCliente(req);
    }

    /** Datos del usuario dueno del token (sirve para restaurar la sesion al recargar la pagina). */
    @GetMapping("/me")
    public UsuarioResponse me(@AuthenticationPrincipal UsuarioDetails usuario) {
        return authService.perfil(usuario.getId());
    }
}
