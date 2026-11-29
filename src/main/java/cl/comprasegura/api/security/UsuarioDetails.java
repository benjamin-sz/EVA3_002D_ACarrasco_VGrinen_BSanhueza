package cl.comprasegura.api.security;

import cl.comprasegura.api.model.EstadoCuenta;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.model.Usuario;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** Usuario autenticado que viaja en el SecurityContext (se obtiene con @AuthenticationPrincipal). */
public class UsuarioDetails implements UserDetails {

    private final Long id;
    private final String correo;
    private final String claveHash;
    private final Rol rol;
    private final boolean habilitado;
    private final String rutProveedor;

    public UsuarioDetails(Usuario u) {
        this.id = u.getId();
        this.correo = u.getCorreo();
        this.claveHash = u.getClaveHash();
        this.rol = u.getRol();
        this.habilitado = u.getEstado() == EstadoCuenta.APROBADA;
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

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getPassword() {
        return claveHash;
    }

    @Override
    public String getUsername() {
        return correo;
    }

    @Override
    public boolean isEnabled() {
        return habilitado;
    }
}
