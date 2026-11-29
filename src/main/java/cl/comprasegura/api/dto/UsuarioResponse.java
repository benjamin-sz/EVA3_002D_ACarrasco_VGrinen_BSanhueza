package cl.comprasegura.api.dto;

import cl.comprasegura.api.model.EstadoCuenta;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.model.Usuario;

/** "rut" solo viene para proveedores. */
public record UsuarioResponse(Long id, String correo, String nombre, Rol rol, EstadoCuenta estado, String rut) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getCorreo(), u.getNombre(), u.getRol(), u.getEstado(),
                u.getProveedor() != null ? u.getProveedor().getRut() : null);
    }
}
