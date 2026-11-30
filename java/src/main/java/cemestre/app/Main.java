package cemestre.app;

import cemestre.carga.CargadorCombinaciones;
import cemestre.carga.ErrorCarga;
import cemestre.modelo.Combinacion;
import cemestre.vista.VentanaPrincipal;
import java.util.List;
import javax.swing.SwingUtilities;

/** punto de entrada de la etapa 4, se ejecuta con java -jar target/cemestre.jar */
public final class Main {

    private Main() {
        // clase de arranque, no se instancia
    }

    public static void main(String[] args) {
        Argumentos argumentos;
        try {
            argumentos = Argumentos.leer(args);
        } catch (IllegalArgumentException e) {
            System.err.println("error: " + e.getMessage());
            uso();
            System.exit(2);
            return;
        }

        if (argumentos.consola()) {
            ejecutarConsola(argumentos);
            return;
        }

        // swing se construye en el hilo de eventos
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
            if (argumentos.resultados() != null) {
                ventana.cargarDesde(argumentos.resultados(), argumentos.catalogos());
            }
        });
    }

    private static void ejecutarConsola(Argumentos argumentos) {
        if (argumentos.resultados() == null) {
            System.err.println("error: --consola necesita los resultados de Prolog");
            uso();
            System.exit(2);
            return;
        }
        try {
            List<Combinacion> combinaciones = new CargadorCombinaciones()
                    .cargar(argumentos.resultados(), argumentos.catalogos());
            SalidaConsola.imprimir(combinaciones);
        } catch (ErrorCarga e) {
            System.err.println("error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void uso() {
        System.err.println("uso: java -jar cemiester.jar [--consola] "
                + "[--resultados resultados.jsonl] [--catalogo catalogo.json]...");
    }
}
