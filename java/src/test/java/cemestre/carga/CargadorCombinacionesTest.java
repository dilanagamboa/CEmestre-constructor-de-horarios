package cemestre.carga;

import static cemestre.carga.Recursos.ruta;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import cemestre.modelo.CombinacionRechazada;
import cemestre.modelo.Dia;
import cemestre.modelo.Horas;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** pruebas de la carga completa: lectura, cruce con el catálogo y errores */
class CargadorCombinacionesTest {

    private static final List<Path> CATALOGOS = List.of(
            Path.of("../data/salida_computadores.json"),
            Path.of("../data/salida_fisica.json"));

    private final CargadorCombinaciones cargador = new CargadorCombinaciones();

    @Test
    void cargaLaSalidaDePrologCruzadaConLosCatalogosReales() throws ErrorCarga {
        List<Combinacion> combinaciones = cargador.cargar(ruta("prolog_resultados.jsonl"), CATALOGOS);

        assertEquals(List.of(21, 1, 130, 215), ids(combinaciones));
        assertEquals(List.of(true, false, false, false),
                combinaciones.stream().map(Combinacion::esValida).toList());
        assertEquals(List.of("", "Balance entre carreras", "Limite de cursos por area", "Cursos incompatibles"),
                combinaciones.stream().map(Combinacion::razon).toList());
        assertEquals(List.of(12, 12, 14, 12),
                combinaciones.stream().map(Combinacion::creditosTotales).toList());
    }

    @Test
    void conservaLaReglaQueReportoProlog() throws ErrorCarga {
        List<Combinacion> combinaciones = cargador.cargar(ruta("prolog_resultados.jsonl"), CATALOGOS);

        CombinacionRechazada balance = assertInstanceOf(CombinacionRechazada.class, combinaciones.get(1));
        assertEquals("balance_carreras", balance.codigoRegla());
        CombinacionRechazada area = assertInstanceOf(CombinacionRechazada.class, combinaciones.get(2));
        assertEquals("limite_por_area", area.codigoRegla());
        CombinacionRechazada incompatibilidad = assertInstanceOf(CombinacionRechazada.class, combinaciones.get(3));
        assertEquals("incompatibilidad", incompatibilidad.codigoRegla());
    }

    @Test
    void traeNombreCreditosYBbloquesDesdeElCatalogoDeC() throws ErrorCarga {
        Combinacion valida = cargador.cargar(ruta("prolog_resultados.jsonl"), CATALOGOS).get(0);

        assertEquals("Calculo superior", valida.pares().get(0).curso().nombre());
        assertEquals(4, valida.pares().get(0).curso().creditos());
        assertEquals(1, valida.pares().get(0).grupo().numero());
        List<BloqueHorario> bloques = valida.pares().get(0).grupo().bloques();
        assertEquals(2, bloques.size());
        assertEquals(Dia.MARTES, bloques.get(0).dia());
        assertEquals(Horas.aMinutos("18:00"), bloques.get(0).inicio());
        assertEquals(Horas.aMinutos("19:50"), bloques.get(0).fin());
        assertEquals(Dia.JUEVES, bloques.get(1).dia());
        assertEquals(4, valida.pares().size());
        assertEquals(5, valida.metricas().dias());
    }

    @Test
    void avisaSiUnCursoDePrologNoEstaEnElCatalogo() {
        ErrorCarga error = assertThrows(ErrorCarga.class,
                () -> cargador.cargar(ruta("prolog_curso_desconocido.jsonl"), CATALOGOS));

        assertTrue(error.getMessage().contains("XX9999"));
        assertTrue(error.getMessage().contains("catálogo de c"));
        assertEquals(0, error.linea());
    }

    @Test
    void avisaSiElGrupoNoEstaEnElCatalogo() {
        ErrorCarga error = assertThrows(ErrorCarga.class,
                () -> cargador.cargar(ruta("prolog_grupo_desconocido.jsonl"), CATALOGOS));

        assertTrue(error.getMessage().contains("grupo 99"));
        assertTrue(error.getMessage().contains("FI1102"));
    }

    @Test
    void exigeAlMenosUnCatalogo() {
        ErrorCarga error = assertThrows(ErrorCarga.class,
                () -> cargador.cargar(ruta("prolog_resultados.jsonl"), List.of()));

        assertTrue(error.getMessage().contains("catálogo de c"));
    }

    @Test
    void unaCombinacionRechazadaNoSeConfundeConUnaValida() throws ErrorCarga {
        List<Combinacion> combinaciones = cargador.cargar(ruta("prolog_resultados.jsonl"), CATALOGOS);

        assertFalse(combinaciones.get(3).esValida());
        assertTrue(combinaciones.get(3).razon().contains("incompatibles"));
    }

    private static List<Integer> ids(List<Combinacion> combinaciones) {
        return combinaciones.stream().map(Combinacion::id).toList();
    }
}
