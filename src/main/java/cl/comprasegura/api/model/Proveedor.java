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

/** Empresa proveedora. El RUT se guarda sin puntos ni guion (ej: 761234560). */
@Entity
@Table(name = "proveedores")
@Getter
@Setter
@NoArgsConstructor
public class Proveedor {

    @Id
    @Column(length = 9)
    private String rut;

    @Column(nullable = false, length = 100)
    private String nombre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_codigo")
    private Categoria categoria;

    // Los siguientes datos vienen del formulario de registro; los proveedores
    // de ejemplo del catalogo inicial no los tienen, por eso son opcionales.
    @Column(length = 13)
    private String telefono;

    private Integer diasEntrega;

    @Column(length = 100)
    private String region;

    @Column(length = 100)
    private String comuna;

    @Column(length = 300)
    private String direccion;

    public Proveedor(String rut, String nombre, Categoria categoria) {
        this.rut = rut;
        this.nombre = nombre;
        this.categoria = categoria;
    }
}
