package cemestre.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** pruebas de validación de los bloques de horario */
class BloqueHorarioTest {

    @Test
    void guardaDiaInicioYFin() {
        BloqueHorario bloque = new BloqueHorario(Dia.MARTES, 570, 680);
        assertEquals(Dia.MARTES, bloque.dia());
        assertEquals(570, bloque.inicio());
        assertEquals(680, bloque.fin());
    }

    @Test
    void rechazaBloquesInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> new BloqueHorario(Dia.LUNES, 600, 600));
        assertThrows(IllegalArgumentException.class, () -> new BloqueHorario(Dia.LUNES, 700, 600));
        assertThrows(IllegalArgumentException.class, () -> new BloqueHorario(Dia.LUNES, -10, 60));
        assertThrows(NullPointerException.class, () -> new BloqueHorario(null, 450, 560));
    }
}
