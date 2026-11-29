package cl.comprasegura.api.controller;

import cl.comprasegura.api.dto.CuentaResponse;
import cl.comprasegura.api.model.EstadoCuenta;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.service.CuentaAdminService;
import cl.comprasegura.api.web.UsuarioActual;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Solo rol ADMIN: cada metodo lo verifica con exigirRol. */
@RestController
@RequestMapping("/api/admin/cuentas")
public class AdminCuentaController {

    private final CuentaAdminService cuentaService;

    public AdminCuentaController(CuentaAdminService cuentaService) {
        this.cuentaService = cuentaService;
    }

    /** ?estado=PENDIENTE | APROBADA | RECHAZADA (opcional) */
    @GetMapping
    public List<CuentaResponse> listar(@RequestParam(required = false) EstadoCuenta estado, UsuarioActual usuario) {
        usuario.exigirRol(Rol.ADMIN);
        return cuentaService.listar(estado);
    }

    @PutMapping("/{id}/aprobar")
    public CuentaResponse aprobar(@PathVariable Long id, UsuarioActual usuario) {
        usuario.exigirRol(Rol.ADMIN);
        return cuentaService.aprobar(id);
    }

    @PutMapping("/{id}/rechazar")
    public CuentaResponse rechazar(@PathVariable Long id, UsuarioActual usuario) {
        usuario.exigirRol(Rol.ADMIN);
        return cuentaService.rechazar(id);
    }
}
