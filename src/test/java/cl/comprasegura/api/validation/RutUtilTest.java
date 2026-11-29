package cl.comprasegura.api.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RutUtilTest {

    @Test
    void aceptaRutsValidos() {
        assertTrue(RutUtil.esValido("761234560"));
        assertTrue(RutUtil.esValido("123456785"));
        assertTrue(RutUtil.esValido(" 123456785 "), "debe ignorar espacios alrededor");
    }

    @Test
    void rechazaPuntosYGuion() {
        assertFalse(RutUtil.esValido("12.345.678-5"));
        assertFalse(RutUtil.esValido("12345678-5"));
    }

    @Test
    void rechazaDigitoVerificadorIncorrecto() {
        assertFalse(RutUtil.esValido("123456784"));
    }

    @Test
    void rechazaLargosYCaracteresInvalidos() {
        assertFalse(RutUtil.esValido("12345"));
        assertFalse(RutUtil.esValido("1234567890"));
        assertFalse(RutUtil.esValido("12A456785"));
        assertFalse(RutUtil.esValido(""));
        assertFalse(RutUtil.esValido(null));
    }

    @Test
    void calculaDigitoVerificadorConK() {
        assertEquals("K", RutUtil.digitoVerificador("0000006"));
        assertTrue(RutUtil.esValido("0000006K"));
        assertTrue(RutUtil.esValido("0000006k"), "la K minuscula tambien se acepta");
    }
}
