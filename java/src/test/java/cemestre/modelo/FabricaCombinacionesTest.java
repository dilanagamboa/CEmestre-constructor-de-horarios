package cemestre.modelo;

import static cemestre.DatosPrueba.bloque;
import static cemestre.DatosPrueba.par;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

/** pruebas de la fábrica: cada veredicto produce la subclase correcta */
class FabricaCombinacionesTest {

    private static final List<ParCursoGrupo> PARES =
            List.of(par("fisica", "CS3404", "Seminario", 2, 1, bloque(Dia.LUNES, "18:00", "20:50")));

    private final FabricaCombinaciones fabrica = new FabricaCombinaciones();

    @Test
    void creaUnaValidaCuandoPrologDiceQueCumple() {
        Combinacion combinacion = fabrica.crear(7, PARES, true, "ninguna", "", 2);

        CombinacionValida valida = assertInstanceOf(CombinacionValida.class, combinacion);
        assertEquals(7, valida.id());
        assertEquals("", valida.razon());
    }

    @Test
    void creaUnaRechazadaConLaReglaYSuDescripcion() {
        Combinacion combinacion = fabrica.crear(8, PARES, false,
                "limite_por_area", "Limite de cursos por area", 2);

        CombinacionRechazada rechazada = assertInstanceOf(CombinacionRechazada.class, combinacion);
        assertEquals("limite_por_area", rechazada.codigoRegla());
        assertEquals("Limite de cursos por area", rechazada.razon());
        assertEquals("Combinación 8 · Rechazada: Limite de cursos por area", rechazada.descripcion());
    }

    @Test
    void unaRechazadaSinDescripcionEsUnErrorDeDatos() {
        assertThrows(IllegalArgumentException.class,
                () -> fabrica.crear(9, PARES, false, "incompatibilidad", "", 2));
    }
}
