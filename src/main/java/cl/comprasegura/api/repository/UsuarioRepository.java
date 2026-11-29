package cl.comprasegura.api.repository;

import cl.comprasegura.api.model.EstadoCuenta;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    List<Usuario> findByRolOrderByFechaCreacionDesc(Rol rol);

    List<Usuario> findByRolAndEstadoOrderByFechaCreacionDesc(Rol rol, EstadoCuenta estado);
}
