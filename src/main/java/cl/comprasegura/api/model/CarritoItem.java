package cl.comprasegura.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Una linea del carrito de un usuario (reemplaza al localStorage del frontend). */
@Entity
@Table(name = "carrito_items",
        uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "producto_codigo"}))
@Getter
@Setter
@NoArgsConstructor
public class CarritoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_codigo")
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;
}
