package cl.comprasegura.api.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.model.Usuario;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Pruebas unitarias del JwtService (no levantan Spring ni la base de datos). */
class JwtServiceTest {

    private static final String SECRETO = "clave-de-prueba-unitaria-con-mas-de-32-caracteres";

    private Usuario usuario(long id) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setRol(Rol.CLIENTE);
        return u;
    }

    @Test
    void tokenGeneradoSeValidaYDevuelveElId() {
        JwtService jwt = new JwtService(SECRETO, 60);
        String token = jwt.generar(usuario(42));
        assertEquals(Optional.of(42L), jwt.validar(token));
        assertEquals(3600, jwt.getDuracionSegundos());
    }

    @Test
    void tokenDeOtraClaveNoEsValido() {
        String token = new JwtService("otra-clave-distinta-tambien-de-mas-de-32-caracteres", 60)
                .generar(usuario(1));
        assertTrue(new JwtService(SECRETO, 60).validar(token).isEmpty());
    }

    @Test
    void textoQueNoEsTokenNoEsValido() {
        JwtService jwt = new JwtService(SECRETO, 60);
        assertTrue(jwt.validar("abc.def.ghi").isEmpty());
        assertTrue(jwt.validar("").isEmpty());
    }

    @Test
    void sinClaveConfiguradaGeneraUnaTemporalYFunciona() {
        JwtService jwt = new JwtService("", 60);
        assertEquals(Optional.of(7L), jwt.validar(jwt.generar(usuario(7))));
    }

    @Test
    void claveCortaOExpiracionInvalidaImpidenArrancar() {
        assertThrows(IllegalStateException.class, () -> new JwtService("corta", 60));
        assertThrows(IllegalStateException.class, () -> new JwtService(SECRETO, 0));
    }
}
