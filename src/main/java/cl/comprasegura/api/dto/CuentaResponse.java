package cl.comprasegura.api.dto;

import cl.comprasegura.api.model.EstadoCuenta;
import cl.comprasegura.api.model.Proveedor;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.model.Usuario;
import java.time.LocalDateTime;

/** Vista de administrador de una cuenta de proveedor (nunca incluye la clave). */
public record CuentaResponse(Long id, String correo, String nombre, Rol rol, EstadoCuenta estado,
                             String rut, String categoria, String telefono, Integer diasEntrega,
                             String region, String comuna, String direccion, LocalDateTime fechaCreacion) {

    public static CuentaResponse de(Usuario u) {
        Proveedor p = u.getProveedor();
        return new CuentaResponse(u.getId(), u.getCorreo(), u.getNombre(), u.getRol(), u.getEstado(),
                p != null ? p.getRut() : null,
                p != null ? p.getCategoria().getCodigo() : null,
                p != null ? p.getTelefono() : null,
                p != null ? p.getDiasEntrega() : null,
                p != null ? p.getRegion() : null,
                p != null ? p.getComuna() : null,
                p != null ? p.getDireccion() : null,
                u.getFechaCreacion());
    }
}
