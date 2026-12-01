package cemestre.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** pruebas de la conversión entre texto HH:MM y minutos */
class HorasTest {

    @Test
    void convierteTextoAMinutosYDeVuelta() {
        assertEquals(450, Horas.aMinutos("07:30"));
        assertEquals("07:30", Horas.aTexto(450));
        assertEquals("20:50", Horas.aTexto(Horas.aMinutos("20:50")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"7:30", "24:00", "07:60", "0730", ""})
    void rechazaHorasMalFormadas(String hora) {
        assertThrows(IllegalArgumentException.class, () -> Horas.aMinutos(hora));
    }

    @Test
    void rechazaMinutosFueraDelDia() {
        assertThrows(IllegalArgumentException.class, () -> Horas.aTexto(-1));
        assertThrows(IllegalArgumentException.class, () -> Horas.aTexto(Horas.MINUTOS_DIA + 1));
    }
}
