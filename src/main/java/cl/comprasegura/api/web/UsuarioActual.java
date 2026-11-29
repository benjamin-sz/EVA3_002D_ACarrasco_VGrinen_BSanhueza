package cl.comprasegura.api.web;

import cl.comprasegura.api.exception.ApiException;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.model.Usuario;
import java.util.Arrays;

/** Usuario que realiza la peticion, identificado por su token JWT ({@code Authorization: Bearer}). */
public class UsuarioActual {

    private final Long id;
    private final Rol rol;
    private final String rutProveedor;

    public UsuarioActual(Usuario u) {
        this.id = u.getId();
        this.rol = u.getRol();
        this.rutProveedor = u.getProveedor() != null ? u.getProveedor().getRut() : null;
    }

    public Long getId() {
        return id;
    }

    public Rol getRol() {
        return rol;
    }

    public String getRutProveedor() {
        return rutProveedor;
    }

    /** Responde 403 si el usuario no tiene ninguno de los roles indicados. */
    public void exigirRol(Rol... permitidos) {
        if (!Arrays.asList(permitidos).contains(rol)) {
            throw ApiException.forbidden("No tiene permisos para realizar esta accion.");
        }
    }
}
