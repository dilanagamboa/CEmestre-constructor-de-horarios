package cemestre.app;

import cemestre.vista.VentanaPrincipal;
import javax.swing.SwingUtilities;

/** punto de entrada de la etapa 4, se ejecuta con java -jar target/cemestre.jar */
public final class Main {

    private Main() {
        // clase de arranque, no se instancia
    }

    public static void main(String[] args) {
        // swing se construye en el hilo de eventos
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
