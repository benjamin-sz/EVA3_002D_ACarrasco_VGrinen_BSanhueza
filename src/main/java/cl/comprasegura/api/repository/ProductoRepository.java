package cl.comprasegura.api.repository;

import cl.comprasegura.api.model.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, String> {

    List<Producto> findByCategoriaCodigoOrderByCodigo(String categoria);

    List<Producto> findByProveedorRutOrderByCodigo(String rut);

    List<Producto> findByCategoriaCodigoAndProveedorRutOrderByCodigo(String categoria, String rut);

    @Query("select p.codigo from Producto p")
    List<String> todosLosCodigos();

    /**
     * Descuenta stock de forma atomica: solo si alcanza. Devuelve 0 filas afectadas si no hay
     * stock suficiente, lo que evita vender de mas cuando dos compras llegan a la vez.
     */
    @Modifying
    @Query("update Producto p set p.stock = p.stock - :cantidad where p.codigo = :codigo and p.stock >= :cantidad")
    int descontarStock(@Param("codigo") String codigo, @Param("cantidad") int cantidad);
}
