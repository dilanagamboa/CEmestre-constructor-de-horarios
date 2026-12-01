package cemestre.modelo;

import static cemestre.DatosPrueba.bloque;
import static cemestre.DatosPrueba.combinacion215;
import static cemestre.DatosPrueba.combinacion272;
import static cemestre.DatosPrueba.par;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

/** pruebas de la jerarquía de combinaciones y de su encapsulamiento */
class CombinacionTest {

    private static final List<ParCursoGrupo> PARES =
            List.of(par("fisica", "CS3404", "Seminario", 2, 1, bloque(Dia.LUNES, "18:00", "20:50")));

    @Test
    void cadaSubclaseRespondeSegunSuTipo() {
        // misma referencia abstracta, distinta respuesta: polimorfismo sin instanceof
        List<Combinacion> combinaciones = List.of(combinacion272(), combinacion215());

        assertEquals(List.of("Válida", "Rechazada"),
                combinaciones.stream().map(Combinacion::estado).toList());
        assertEquals(List.of("", "Cursos incompatibles"),
                combinaciones.stream().map(Combinacion::razon).toList());
        assertEquals(List.of("Combinación 272 · Válida",
                        "Combinación 215 · Rechazada: Cursos incompatibles"),
                combinaciones.stream().map(Combinacion::descripcion).toList());
    }

    @Test
    void guardaLosDatosQueDioProlog() {
        CombinacionRechazada rechazada = combinacion215();
        assertEquals(215, rechazada.id());
        assertEquals(4, rechazada.pares().size());
        assertEquals(12, rechazada.creditosTotales());
        assertEquals("incompatibilidad", rechazada.codigoRegla());
    }

    @Test
    void susParesNoSePuedenModificar() {
        Combinacion combinacion = combinacion272();
        assertThrows(UnsupportedOperationException.class, () -> combinacion.pares().clear());
    }

    @Test
    void rechazaDatosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> new CombinacionValida(0, PARES, 2));
        assertThrows(IllegalArgumentException.class, () -> new CombinacionValida(1, List.of(), 2));
        assertThrows(IllegalArgumentException.class, () -> new CombinacionValida(1, PARES, -2));
        assertThrows(IllegalArgumentException.class,
                () -> new CombinacionRechazada(1, PARES, 2, "incompatibilidad", ""));
    }
}
