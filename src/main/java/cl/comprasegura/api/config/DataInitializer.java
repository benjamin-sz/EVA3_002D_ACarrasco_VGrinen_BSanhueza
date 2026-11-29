package cl.comprasegura.api.config;

import cl.comprasegura.api.model.Categoria;
import cl.comprasegura.api.model.EstadoCuenta;
import cl.comprasegura.api.model.Producto;
import cl.comprasegura.api.model.Proveedor;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.model.Usuario;
import cl.comprasegura.api.repository.CategoriaRepository;
import cl.comprasegura.api.repository.ProductoRepository;
import cl.comprasegura.api.repository.ProveedorRepository;
import cl.comprasegura.api.repository.UsuarioRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga al primer arranque los datos que el frontend traia fijos en productos.js
 * y crea el administrador inicial. Es idempotente: no duplica nada si ya existen.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CategoriaRepository categorias;
    private final ProveedorRepository proveedores;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final String adminCorreo;
    private final String adminPassword;

    public DataInitializer(CategoriaRepository categorias, ProveedorRepository proveedores,
                           ProductoRepository productos, UsuarioRepository usuarios, PasswordEncoder encoder,
                           @Value("${app.admin.correo}") String adminCorreo,
                           @Value("${app.admin.password:}") String adminPassword) {
        this.categorias = categorias;
        this.proveedores = proveedores;
        this.productos = productos;
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.adminCorreo = adminCorreo.trim().toLowerCase();
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (categorias.count() == 0) {
            cargarCatalogoInicial();
        }
        crearAdministrador();
    }

    private void cargarCatalogoInicial() {
        Categoria c1 = new Categoria("CAT001", "Materiales de construccion");
        Categoria c2 = new Categoria("CAT002", "Herramientas");
        Categoria c3 = new Categoria("CAT003", "Pinturas");
        Categoria c4 = new Categoria("CAT004", "Materiales electricos");
        Categoria c5 = new Categoria("CAT005", "Ferreteria");
        categorias.saveAll(List.of(c1, c2, c3, c4, c5));

        Proveedor p1 = new Proveedor("761234560", "Maderas del Sur", c1);
        Proveedor p2 = new Proveedor("772345674", "Herramientas Chile", c2);
        Proveedor p3 = new Proveedor("783456788", "Pinturas Andinas", c3);
        Proveedor p4 = new Proveedor("794567891", "Electricidad Central", c4);
        Proveedor p5 = new Proveedor("705678901", "Ferreteria Nacional", c5);
        proveedores.saveAll(List.of(p1, p2, p3, p4, p5));

        productos.saveAll(List.of(
                new Producto("P001", "Cemento Portland 25 kg", c1, p1, 6490, 120, "/img/prod-cemento.jpg"),
                new Producto("P002", "Fierro estriado 8 mm", c1, p1, 4290, 200, "/img/prod-fierro.jpg"),
                new Producto("P003", "Taladro percutor 750W", c2, p2, 54990, 18, "/img/prod-taladro.jpg"),
                new Producto("P004", "Sierra circular 1400W", c2, p2, 79990, 9, "/img/prod-sierra.jpg"),
                new Producto("P005", "Latex interior 1 galon", c3, p3, 18990, 45, "/img/prod-latex.jpg"),
                new Producto("P006", "Esmalte sintetico 1 litro", c3, p3, 9990, 60, "/img/prod-esmalte.jpg"),
                new Producto("P007", "Cable 2.5 mm rollo 100 m", c4, p4, 32990, 30, "/img/prod-cable.jpg"),
                new Producto("P008", "Interruptor simple", c4, p4, 2490, 150, "/img/prod-interruptor.jpg"),
                new Producto("P009", "Set de tornillos 500 pzas", c5, p5, 8990, 12, "/img/prod-tornillos.jpg"),
                new Producto("P010", "Caja de clavos 1 kg", c5, p5, 3490, 4, "/img/prod-clavos.jpg")));

        log.info("Catalogo inicial cargado: 5 categorias, 5 proveedores y 10 productos.");
    }

    private void crearAdministrador() {
        if (adminPassword.isBlank()) {
            log.warn("ADMIN_PASSWORD no esta definida: no se creo el administrador. "
                    + "Sin el no podra aprobar proveedores.");
            return;
        }
        if (usuarios.existsByCorreo(adminCorreo)) {
            return;
        }
        Usuario admin = new Usuario();
        admin.setCorreo(adminCorreo);
        admin.setNombre("Administrador");
        admin.setClaveHash(encoder.encode(adminPassword));
        admin.setRol(Rol.ADMIN);
        admin.setEstado(EstadoCuenta.APROBADA);
        usuarios.save(admin);
        log.info("Administrador inicial creado: {}", adminCorreo);
    }
}
