package cl.comprasegura.api.service;

import cl.comprasegura.api.dto.CuentaResponse;
import cl.comprasegura.api.exception.ApiException;
import cl.comprasegura.api.model.EstadoCuenta;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.model.Usuario;
import cl.comprasegura.api.repository.UsuarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** El administrador aprueba o rechaza las solicitudes de registro de proveedores. */
@Service
@Transactional
public class CuentaAdminService {

    private final UsuarioRepository usuarioRepository;

    public CuentaAdminService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<CuentaResponse> listar(EstadoCuenta estado) {
        List<Usuario> cuentas = (estado == null)
                ? usuarioRepository.findByRolOrderByFechaCreacionDesc(Rol.PROVEEDOR)
                : usuarioRepository.findByRolAndEstadoOrderByFechaCreacionDesc(Rol.PROVEEDOR, estado);
        return cuentas.stream().map(CuentaResponse::de).toList();
    }

    public CuentaResponse aprobar(Long id) {
        return cambiarEstado(id, EstadoCuenta.APROBADA);
    }

    public CuentaResponse rechazar(Long id) {
        return cambiarEstado(id, EstadoCuenta.RECHAZADA);
    }

    private CuentaResponse cambiarEstado(Long id, EstadoCuenta nuevo) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("La cuenta no existe."));
        if (usuario.getRol() != Rol.PROVEEDOR) {
            throw ApiException.badRequest("Solo se pueden gestionar cuentas de proveedores.");
        }
        usuario.setEstado(nuevo);
        return CuentaResponse.de(usuarioRepository.save(usuario));
    }
}
