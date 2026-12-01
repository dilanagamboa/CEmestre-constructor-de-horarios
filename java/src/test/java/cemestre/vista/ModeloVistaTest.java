package cemestre.vista;

import static cemestre.DatosPrueba.combinacion215;
import static cemestre.DatosPrueba.combinacion272;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import cemestre.modelo.Combinacion;
import cemestre.orden.CriterioOrden;
import cemestre.orden.HoraSalidaCriterio;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** pruebas del filtro y del orden de la lista sin modificar las combinaciones */
class ModeloVistaTest {

    private final ModeloVista modelo = new ModeloVista();

    @BeforeEach
    void cargarCombinaciones() {
        modelo.setCombinaciones(List.of(combinacion215(), combinacion272()));
    }

    @Test
    void ordenaConLosCuatroCriteriosDeLaFabrica() {
        for (CriterioOrden criterio : modelo.criteriosDisponibles()) {
            modelo.setCriterio(criterio);
            List<Integer> esperado = switch (criterio.nombre()) {
                case HoraSalidaCriterio.NOMBRE -> List.of(215, 272);
                default -> List.of(272, 215);
            };
            assertEquals(esperado, ids(modelo.visibles()), criterio.nombre());
        }
    }

    @Test
    void filtraValidasRechazadasYTodas() {
        modelo.setFiltro(FiltroCombinaciones.VALIDAS);
        assertEquals(List.of(272), ids(modelo.visibles()));

        modelo.setFiltro(FiltroCombinaciones.RECHAZADAS);
        assertEquals(List.of(215), ids(modelo.visibles()));

        modelo.setFiltro(FiltroCombinaciones.TODAS);
        assertEquals(2, modelo.visibles().size());
    }

    @Test
    void cambiarElCriterioNoModificaElOrdenOriginal() {
        List<Combinacion> original = modelo.todas();
        modelo.setCriterio(new HoraSalidaCriterio());
        modelo.visibles();

        assertEquals(List.of(215, 272), ids(original));
        assertSame(original, modelo.todas());
    }

    @Test
    void cuentaValidasYRechazadas() {
        assertEquals(2, modelo.total());
        assertEquals(1, modelo.cantidadValidas());
        assertEquals(1, modelo.cantidadRechazadas());
    }

    private static List<Integer> ids(List<Combinacion> combinaciones) {
        return combinaciones.stream().map(Combinacion::id).toList();
    }
}
