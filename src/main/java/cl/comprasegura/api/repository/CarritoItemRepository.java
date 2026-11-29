package cl.comprasegura.api.repository;

import cl.comprasegura.api.model.CarritoItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarritoItemRepository extends JpaRepository<CarritoItem, Long> {

    List<CarritoItem> findByUsuarioIdOrderByIdAsc(Long usuarioId);

    Optional<CarritoItem> findByUsuarioIdAndProductoCodigo(Long usuarioId, String codigo);

    void deleteByUsuarioId(Long usuarioId);

    void deleteByUsuarioIdAndProductoCodigo(Long usuarioId, String codigo);

    void deleteByProductoCodigo(String codigo);
}
