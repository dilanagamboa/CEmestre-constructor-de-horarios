package cemestre.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** pruebas de la conversión entre códigos del catálogo y días */
class DiaTest {

    @Test
    void traduceLosCodigosDelCatalogo() {
        assertEquals(Dia.LUNES, Dia.desdeCodigo("MON"));
        assertEquals(Dia.SABADO, Dia.desdeCodigo("SAT"));
        assertEquals("Miércoles", Dia.desdeCodigo("WED").etiqueta());
    }

    @Test
    void rechazaCodigoDesconocido() {
        assertThrows(IllegalArgumentException.class, () -> Dia.desdeCodigo("SUN"));
    }
}
