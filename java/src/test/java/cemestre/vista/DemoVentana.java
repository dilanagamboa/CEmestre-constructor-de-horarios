package cemestre.vista;

import static cemestre.DatosPrueba.combinacion215;
import static cemestre.DatosPrueba.combinacion272;

import java.util.List;
import javax.swing.SwingUtilities;

/** revisión manual: abre la ventana con las combinaciones de prueba (no va en el jar) */
public final class DemoVentana {

    private DemoVentana() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.mostrarCombinaciones(List.of(combinacion272(), combinacion215()));
            ventana.setVisible(true);
        });
    }
}
