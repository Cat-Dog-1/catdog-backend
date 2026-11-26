package cl.duoc.catdog;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cl.duoc.catdog.dto.Validaciones;
import org.junit.jupiter.api.Test;

class ValidacionesTest {

    @Test
    void aceptaRunConDigitoVerificadorCorrecto() {
        assertTrue(Validaciones.runValido("111111111"));
        assertTrue(Validaciones.runValido("190110222"));
        assertTrue(Validaciones.runValido("123456785"));
    }

    @Test
    void rechazaRunConDigitoIncorrectoOFormatoInvalido() {
        assertFalse(Validaciones.runValido("111111112"));
        assertFalse(Validaciones.runValido("11.111.111-1"));
        assertFalse(Validaciones.runValido(""));
        assertFalse(Validaciones.runValido(null));
    }
}
