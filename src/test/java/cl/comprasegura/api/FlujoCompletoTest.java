package cl.comprasegura.api;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Pruebas de integracion con H2 en memoria y sesion con JWT ({@code Authorization: Bearer <token>}).
 * Cada prueba usa datos propios para no depender del orden de ejecucion.
 */
@SpringBootTest
@AutoConfigureMockMvc
class FlujoCompletoTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @Value("${app.jwt.secret}")
    private String secretoJwt;

    // ------------------------------------------------------------ utilidades

    /** "token" es el JWT del login (o null para una peticion sin sesion). */
    private ResultActions enviar(MockHttpServletRequestBuilder req, String token, Object cuerpo)
            throws Exception {
        if (token != null) {
            req.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        if (cuerpo != null) {
            req.contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(cuerpo));
        }
        return mvc.perform(req);
    }

    private String login(String correo, String clave) throws Exception {
        String respuesta = enviar(post("/api/auth/login"), null, Map.of("correo", correo, "clave", clave))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(respuesta).get("token").asText();
    }

    /** Token firmado con la clave indicada, para simular tokens falsificados o vencidos. */
    private String tokenManual(String secreto, String sub, Date expira) {
        return Jwts.builder()
                .subject(sub)
                .issuedAt(new Date(expira.getTime() - 3_600_000))
                .expiration(expira)
                .signWith(new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256"), Jwts.SIG.HS256)
                .compact();
    }

    private Date enUnaHora() {
        return new Date(System.currentTimeMillis() + 3_600_000);
    }

    private Map<String, Object> proveedorValido(String rut, String correo) {
        return Map.of(
                "rut", rut, "nombre", "Proveedor de Prueba", "correo", correo,
                "telefono", "+56 912345678", "categoria", "CAT001", "dias", 5,
                "region", "Region Metropolitana de Santiago", "comuna", "Santiago",
                "direccion", "Calle Falsa 123", "clave", "Prov12345");
    }

    private Map<String, Object> productoValido(String nombre) {
        return Map.of("nombre", nombre, "categoria", "CAT001", "precio", 1990, "stock", 10,
                "imagen", "/img/prod-cemento.jpg");
    }

    // ------------------------------------------------------------ catalogo publico

    @Test
    void catalogoEsPublico() throws Exception {
        enviar(get("/api/productos"), null, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(10)));

        enviar(get("/api/productos?categoria=CAT003"), null, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        enviar(get("/api/productos/P001"), null, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Cemento Portland 25 kg")))
                .andExpect(jsonPath("$.nombreProveedor", is("Maderas del Sur")));

        enviar(get("/api/productos/P999"), null, null)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje", is("El producto solicitado no existe.")));

        enviar(get("/api/categorias"), null, null).andExpect(jsonPath("$", hasSize(5)));
        enviar(get("/api/regiones"), null, null).andExpect(jsonPath("$", hasSize(16)));
        enviar(get("/api/health"), null, null).andExpect(jsonPath("$.status", is("UP")));
    }

    // ------------------------------------------------------------ seguridad

    @Test
    void rutasProtegidasExigenToken() throws Exception {
        enviar(get("/api/carrito"), null, null).andExpect(status().isUnauthorized());
        enviar(post("/api/productos"), null, productoValido("X")).andExpect(status().isUnauthorized());
        enviar(get("/api/carrito"), "no-es-un-token", null).andExpect(status().isUnauthorized());
        enviar(get("/api/admin/cuentas"), null, null).andExpect(status().isUnauthorized());

        // El mecanismo anterior (cabecera X-Usuario-Id) ya no da acceso
        mvc.perform(get("/api/carrito").header("X-Usuario-Id", "1")).andExpect(status().isUnauthorized());

        // Sin el prefijo "Bearer " tampoco
        String token = login("admin@comprasegura.cl", "Admin1234");
        mvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginEntregaTokenQueAbreLasRutasProtegidas() throws Exception {
        enviar(post("/api/auth/login"), null, Map.of("correo", "admin@comprasegura.cl", "clave", "Admin1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.tipo", is("Bearer")))
                .andExpect(jsonPath("$.expiraEn", is(3600)))
                .andExpect(jsonPath("$.usuario.rol", is("ADMIN")))
                .andExpect(jsonPath("$.usuario.correo", is("admin@comprasegura.cl")));

        String token = login("admin@comprasegura.cl", "Admin1234");
        enviar(get("/api/auth/me"), token, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol", is("ADMIN")));
    }

    @Test
    void tokenAlteradoVencidoODeOtraClaveDa401() throws Exception {
        String token = login("admin@comprasegura.cl", "Admin1234");

        // Firma alterada (se cambia un caracter en medio de la firma)
        int i = token.lastIndexOf('.') + 5;
        char c = token.charAt(i);
        String alterado = token.substring(0, i) + (c == 'x' ? 'y' : 'x') + token.substring(i + 1);
        enviar(get("/api/auth/me"), alterado, null).andExpect(status().isUnauthorized());

        // Firmado con otra clave
        String ajeno = tokenManual("otra-clave-que-no-es-la-del-servidor-1234567", "1", enUnaHora());
        enviar(get("/api/auth/me"), ajeno, null).andExpect(status().isUnauthorized());

        // Vencido
        String vencido = tokenManual(secretoJwt, "1", new Date(System.currentTimeMillis() - 60_000));
        enviar(get("/api/auth/me"), vencido, null)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje", is("La sesion no es valida o expiro. Inicie sesion nuevamente.")));

        // Firma valida pero el usuario no existe
        String inexistente = tokenManual(secretoJwt, "999999", enUnaHora());
        enviar(get("/api/carrito"), inexistente, null).andExpect(status().isUnauthorized());
    }

    @Test
    void loginConClaveIncorrectaDa401() throws Exception {
        enviar(post("/api/auth/login"), null, Map.of("correo", "admin@comprasegura.cl", "clave", "Incorrecta1"))
                .andExpect(status().isUnauthorized());
        enviar(post("/api/auth/login"), null, Map.of("correo", "noexiste@x.cl", "clave", "Incorrecta1"))
                .andExpect(status().isUnauthorized());
    }

    // ------------------------------------------------------------ registro y aprobacion

    @Test
    void proveedorSeRegistraEsAprobadoYGestionaSusProductos() throws Exception {
        String rut = "123456785";
        String correo = "contacto@proveedor-prueba.cl";

        // 1. Registro: queda pendiente
        enviar(post("/api/auth/registro-proveedor"), null, proveedorValido(rut, correo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario.estado", is("PENDIENTE")))
                .andExpect(jsonPath("$.usuario.rol", is("PROVEEDOR")));

        // 2. Duplicado (mismo RUT) -> 409
        enviar(post("/api/auth/registro-proveedor"), null, proveedorValido(rut, "otro@proveedor-prueba.cl"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", is("Este usuario ya se encuentra registrado.")));

        // 3. No puede ingresar mientras este pendiente
        enviar(post("/api/auth/login"), null, Map.of("correo", correo, "clave", "Prov12345"))
                .andExpect(status().isForbidden());

        // 4. El admin lo ve en pendientes y lo aprueba
        String admin = login("admin@comprasegura.cl", "Admin1234");
        String lista = enviar(get("/api/admin/cuentas?estado=PENDIENTE"), admin, null)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        long id = 0;
        for (var cuenta : mapper.readTree(lista)) {
            if (correo.equals(cuenta.get("correo").asText())) {
                id = cuenta.get("id").asLong();
            }
        }
        enviar(put("/api/admin/cuentas/" + id + "/aprobar"), admin, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("APROBADA")));

        // 5. Ahora si ingresa y crea un producto (queda asociado a su RUT)
        String sesion = login(correo, "Prov12345");
        String creado = enviar(post("/api/productos"), sesion, productoValido("Producto del proveedor"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rut", is(rut)))
                .andReturn().getResponse().getContentAsString();
        String codigo = mapper.readTree(creado).get("codigo").asText();

        // 6. Puede editar y borrar el suyo...
        enviar(put("/api/productos/" + codigo), sesion, productoValido("Nombre editado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Nombre editado")));

        // ...pero no productos de otro proveedor
        enviar(put("/api/productos/P001"), sesion, productoValido("Intento ajeno"))
                .andExpect(status().isForbidden());
        enviar(delete("/api/productos/P001"), sesion, null).andExpect(status().isForbidden());

        enviar(delete("/api/productos/" + codigo), sesion, null).andExpect(status().isNoContent());
        enviar(get("/api/productos/" + codigo), null, null).andExpect(status().isNotFound());

        // 7. Un proveedor no entra a las rutas de administrador
        enviar(get("/api/admin/cuentas"), sesion, null).andExpect(status().isForbidden());
    }

    @Test
    void registroConDatosInvalidosDevuelveErroresPorCampo() throws Exception {
        Map<String, Object> malo = new HashMap<>(proveedorValido("123456784", "no-es-correo"));
        malo.put("clave", "corta");
        malo.put("comuna", "Arica"); // no pertenece a la region Metropolitana

        enviar(post("/api/auth/registro-proveedor"), null, malo)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.rut").exists())
                .andExpect(jsonPath("$.errores.correo").exists())
                .andExpect(jsonPath("$.errores.clave").exists());

        // Con datos validos de formato pero comuna que no corresponde a la region
        Map<String, Object> comunaMala = new HashMap<>(proveedorValido("111111111", "x@y-prueba.cl"));
        comunaMala.put("comuna", "Arica");
        enviar(post("/api/auth/registro-proveedor"), null, comunaMala)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", is("La comuna no corresponde a la region seleccionada.")));
    }

    @Test
    void clienteNoPuedeCrearProductos() throws Exception {
        enviar(post("/api/auth/registro-cliente"), null,
                Map.of("nombre", "Cliente Uno", "correo", "cliente1@empresa.cl", "clave", "Cliente123"))
                .andExpect(status().isCreated());
        String sesion = login("cliente1@empresa.cl", "Cliente123");

        enviar(post("/api/productos"), sesion, productoValido("No permitido")).andExpect(status().isForbidden());
        enviar(get("/api/auth/me"), sesion, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol", is("CLIENTE")));
    }

    // ------------------------------------------------------------ carrito y compra

    @Test
    void carritoRespetaStockYLaCompraDescuentaInventario() throws Exception {
        enviar(post("/api/auth/registro-cliente"), null,
                Map.of("nombre", "Cliente Dos", "correo", "cliente2@empresa.cl", "clave", "Cliente123"))
                .andExpect(status().isCreated());
        String sesion = login("cliente2@empresa.cl", "Cliente123");

        // P010 (Caja de clavos) tiene stock 4 y precio 3490
        enviar(post("/api/carrito/items"), sesion, Map.of("codigo", "P010"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadTotal", is(1)));

        // Pedir 99 unidades se recorta al stock disponible, como hacia el frontend
        enviar(put("/api/carrito/items/P010"), sesion, Map.of("cantidad", 99))
                .andExpect(jsonPath("$.items[0].cantidad", is(4)))
                .andExpect(jsonPath("$.total", is(13960)));

        // Ya esta en el maximo: agregar una mas da conflicto
        enviar(post("/api/carrito/items"), sesion, Map.of("codigo", "P010")).andExpect(status().isConflict());

        // Pagar: crea el pedido, descuenta el stock y vacia el carrito
        enviar(post("/api/pedidos"), sesion, null)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total", is(13960)))
                .andExpect(jsonPath("$.items[0].codigo", is("P010")));

        enviar(get("/api/productos/P010"), null, null).andExpect(jsonPath("$.stock", is(0)));
        enviar(get("/api/carrito"), sesion, null).andExpect(jsonPath("$.items", hasSize(0)));
        enviar(get("/api/pedidos"), sesion, null).andExpect(jsonPath("$", hasSize(1)));

        // Sin stock ya no se puede agregar, y pagar con carrito vacio es un error
        enviar(post("/api/carrito/items"), sesion, Map.of("codigo", "P010")).andExpect(status().isConflict());
        enviar(post("/api/pedidos"), sesion, null).andExpect(status().isBadRequest());
    }
}
