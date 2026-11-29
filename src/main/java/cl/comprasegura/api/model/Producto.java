package cl.comprasegura.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
public class Producto {

    @Id
    @Column(length = 10)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String nombre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_codigo")
    private Categoria categoria;

    @ManyToOne(optional = false)
    @JoinColumn(name = "proveedor_rut")
    private Proveedor proveedor;

    /** Precio en pesos chilenos (sin decimales). */
    @Column(nullable = false)
    private Integer precio;

    @Column(nullable = false)
    private Integer stock;

    /** Ruta de la imagen en el frontend, ej: /img/prod-cemento.jpg */
    @Column(length = 255)
    private String imagen;

    public Producto(String codigo, String nombre, Categoria categoria, Proveedor proveedor,
                    Integer precio, Integer stock, String imagen) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.proveedor = proveedor;
        this.precio = precio;
        this.stock = stock;
        this.imagen = imagen;
    }
}
