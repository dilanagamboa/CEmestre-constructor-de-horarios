package cemestre.modelo;

import static cemestre.DatosPrueba.bloque;
import static cemestre.DatosPrueba.combinacion215;
import static cemestre.DatosPrueba.combinacion272;
import static cemestre.DatosPrueba.par;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** pruebas de días, huecos y horas promedio en casos límite */
class MetricasTest {

    @Test
    void calculaLasMetricasDeUnaCombinacionValida() {
        Metricas metricas = combinacion272().metricas();

        assertEquals(2, metricas.dias());
        assertEquals(360, metricas.minutosHueco());
        assertEquals(570, metricas.minutosInicioPromedio(), 0.001);
        assertEquals(1190, metricas.minutosSalidaPromedio(), 0.001);
        assertEquals("09:30", metricas.horaInicioTexto());
        assertEquals("19:50", metricas.horaSalidaTexto());
        assertEquals(Map.of("computadores", 7, "fisica", 7), metricas.creditosPorCarrera());
        assertEquals(7, metricas.creditosDe("computadores"));
        assertEquals(0, metricas.creditosDe("electrica"));
    }

    @Test
    void calculaLasMetricasDeUnaCombinacionRechazada() {
        Metricas metricas = combinacion215().metricas();

        assertEquals(5, metricas.dias());
        assertEquals(800, metricas.minutosHueco());
        assertEquals(624, metricas.minutosInicioPromedio(), 0.001);
        assertEquals(950, metricas.minutosSalidaPromedio(), 0.001);
        assertEquals("10:24", metricas.horaInicioTexto());
        assertEquals("15:50", metricas.horaSalidaTexto());
        assertEquals(Map.of("computadores", 7, "fisica", 5), metricas.creditosPorCarrera());
    }

    @Test
    void unSoloDiaSinHuecosYEnSabado() {
        Combinacion combinacion = new CombinacionValida(9, List.of(
                par("fisica", "FI1102", "Fisica general II", 3, 1,
                        bloque(Dia.SABADO, "07:30", "09:20"),
                        bloque(Dia.SABADO, "09:20", "11:20"))), 3);

        Metricas metricas = combinacion.metricas();
        assertEquals(1, metricas.dias());
        assertEquals(0, metricas.minutosHueco());
        assertEquals(450, metricas.minutosInicioPromedio(), 0.001);
        assertEquals(680, metricas.minutosSalidaPromedio(), 0.001);
        assertEquals("07:30", metricas.horaInicioTexto());
        assertEquals("11:20", metricas.horaSalidaTexto());
    }

    @Test
    void dosBloquesSolapadosNoGeneranHuecoNegativo() {
        Combinacion combinacion = new CombinacionValida(10, List.of(
                par("fisica", "FI1102", "Fisica general II", 3, 1,
                        bloque(Dia.LUNES, "07:30", "10:00")),
                par("fisica", "MA1103", "Calculo", 4, 1,
                        bloque(Dia.LUNES, "09:00", "11:00"))), 7);

        Metricas metricas = combinacion.metricas();
        assertEquals(1, metricas.dias());
        assertEquals(0, metricas.minutosHueco());
        assertEquals("11:00", metricas.horaSalidaTexto());
    }
}
