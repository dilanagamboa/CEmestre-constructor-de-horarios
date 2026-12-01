package cemestre.vista;

import static cemestre.DatosPrueba.combinacion215;
import static cemestre.DatosPrueba.combinacion272;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** pruebas del texto del panel de detalle para combinaciones válidas y rechazadas */
class PanelDetalleTest {

    private final PanelDetalle panel = new PanelDetalle();

    @Test
    void muestraCreditosMetricasYCreditoPorCarrera() {
        panel.mostrar(combinacion272());

        String resumen = panel.textoResumen();
        assertTrue(resumen.contains("Créditos: 14"));
        assertTrue(resumen.contains("computadores 7"));
        assertTrue(resumen.contains("fisica 7"));
        assertTrue(resumen.contains("Días: 2"));
        assertTrue(resumen.contains("Huecos: 360 min"));
        assertTrue(resumen.contains("Inicio promedio: 09:30"));
        assertTrue(resumen.contains("Salida promedio: 19:50"));
        assertEquals(" ", panel.textoRazon());
    }

    @Test
    void destacaLaRazonCuandoLaCombinacionEsRechazada() {
        panel.mostrar(combinacion215());

        assertEquals("Motivo: Cursos incompatibles", panel.textoRazon());
    }

    @Test
    void limpiarVuelveAlMensajeInicial() {
        panel.mostrar(combinacion272());
        panel.limpiar();

        assertEquals(" ", panel.textoResumen());
        assertEquals(" ", panel.textoRazon());
    }
}
