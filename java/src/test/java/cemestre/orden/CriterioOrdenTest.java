package cemestre.orden;

import static cemestre.DatosPrueba.combinacion215;
import static cemestre.DatosPrueba.combinacion272;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cemestre.modelo.Combinacion;
import cemestre.modelo.CombinacionValida;
import java.util.List;
import org.junit.jupiter.api.Test;

/** pruebas de los cuatro criterios de orden y del desempate por id */
class CriterioOrdenTest {

    private final FabricaCriterios fabrica = new FabricaCriterios();

    @Test
    void laFabricaOfreceLosCuatroCriterios() {
        List<CriterioOrden> criterios = fabrica.disponibles();

        assertEquals(4, criterios.size());
        assertEquals(MenosDiasCriterio.NOMBRE, criterios.get(0).nombre());
        assertEquals(MenosHuecosCriterio.NOMBRE, criterios.get(1).nombre());
        assertEquals(HoraInicioCriterio.NOMBRE, criterios.get(2).nombre());
        assertEquals(HoraSalidaCriterio.NOMBRE, criterios.get(3).nombre());
        assertEquals(criterios.get(0), fabrica.predeterminado());
    }

    @Test
    void creaCadaCriterioPorSuNombre() {
        assertTrue(fabrica.porNombre(MenosDiasCriterio.NOMBRE) instanceof MenosDiasCriterio);
        assertTrue(fabrica.porNombre(MenosHuecosCriterio.NOMBRE) instanceof MenosHuecosCriterio);
        assertTrue(fabrica.porNombre(HoraInicioCriterio.NOMBRE) instanceof HoraInicioCriterio);
        assertTrue(fabrica.porNombre(HoraSalidaCriterio.NOMBRE) instanceof HoraSalidaCriterio);
    }

    @Test
    void rechazaUnNombreDesconocido() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> fabrica.porNombre("Más divertido"));
        assertTrue(error.getMessage().contains("Más divertido"));
    }

    @Test
    void menosDiasOrdenaPrimeroLaCombinacionMasCompacta() {
        List<Combinacion> ordenadas = ordenar(new MenosDiasCriterio());

        assertEquals(List.of(272, 215), ids(ordenadas));
    }

    @Test
    void menosHuecosOrdenaPrimeroLaDeMenosMinutosLibres() {
        List<Combinacion> ordenadas = ordenar(new MenosHuecosCriterio());

        assertEquals(List.of(272, 215), ids(ordenadas));
    }

    @Test
    void horaDeInicioOrdenaDeMenorAMayor() {
        List<Combinacion> ordenadas = ordenar(new HoraInicioCriterio());

        assertEquals(List.of(272, 215), ids(ordenadas));
    }

    @Test
    void horaDeSalidaOrdenaPrimeroLaQueTerminaMasTemprano() {
        List<Combinacion> ordenadas = ordenar(new HoraSalidaCriterio());

        assertEquals(List.of(215, 272), ids(ordenadas));
    }

    @Test
    void todosLosCriteriosDesempatanPorId() {
        Combinacion cinco = new CombinacionValida(5, combinacion272().pares(), 14);
        Combinacion tres = new CombinacionValida(3, combinacion272().pares(), 14);
        List<Combinacion> combinaciones = List.of(cinco, tres);

        for (CriterioOrden criterio : fabrica.disponibles()) {
            List<Combinacion> ordenadas = combinaciones.stream().sorted(criterio.comparador()).toList();
            assertEquals(List.of(3, 5), ids(ordenadas), criterio.nombre());
        }
    }

    private List<Combinacion> ordenar(CriterioOrden criterio) {
        return List.of(combinacion215(), combinacion272()).stream()
                .sorted(criterio.comparador())
                .toList();
    }

    private static List<Integer> ids(List<Combinacion> combinaciones) {
        return combinaciones.stream().map(Combinacion::id).toList();
    }
}
