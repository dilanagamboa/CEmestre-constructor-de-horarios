package cemestre.app;

import cemestre.modelo.Combinacion;
import cemestre.orden.CriterioOrden;
import cemestre.orden.FabricaCriterios;
import java.util.List;

/** salida de consola para comprobar la carga y el orden sin abrir la interfaz */
final class SalidaConsola {

    private SalidaConsola() {
    }

    /** imprime el resumen y luego la lista completa ordenada con cada criterio */
    static void imprimir(List<Combinacion> combinaciones) {
        long validas = combinaciones.stream().filter(Combinacion::esValida).count();
        System.out.printf("Combinaciones: %d (%d válidas, %d rechazadas)%n",
                combinaciones.size(), validas, combinaciones.size() - validas);

        FabricaCriterios fabrica = new FabricaCriterios();
        for (CriterioOrden criterio : fabrica.disponibles()) {
            System.out.println();
            System.out.println("== " + criterio.nombre() + " ==");
            combinaciones.stream().sorted(criterio.comparador()).forEach(SalidaConsola::linea);
        }
    }

    // una fila por combinación: id, estado, créditos, métricas y razón si fue rechazada
    private static void linea(Combinacion combinacion) {
        String razon = combinacion.esValida() ? "" : "  (" + combinacion.razon() + ")";
        System.out.printf("%4d  %-9s  %2d cr  %d días  %3d min  inicio %s  salida %s%s%n",
                combinacion.id(), combinacion.estado(), combinacion.creditosTotales(),
                combinacion.metricas().dias(), combinacion.metricas().minutosHueco(),
                combinacion.metricas().horaInicioTexto(), combinacion.metricas().horaSalidaTexto(),
                razon);
    }
}
