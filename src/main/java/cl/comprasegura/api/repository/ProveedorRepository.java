package cl.comprasegura.api.repository;

import cl.comprasegura.api.model.EstadoCuenta;
import cl.comprasegura.api.model.Proveedor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProveedorRepository extends JpaRepository<Proveedor, String> {

    /** Proveedores visibles al publico: excluye los que tienen una cuenta aun no aprobada. */
    @Query("""
            select p from Proveedor p
            where not exists (
                select u.id from Usuario u where u.proveedor = p and u.estado <> :estado
            )
            order by p.nombre
            """)
    List<Proveedor> findVisibles(@Param("estado") EstadoCuenta estadoVisible);
}
