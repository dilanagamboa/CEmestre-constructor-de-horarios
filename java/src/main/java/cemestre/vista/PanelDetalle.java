package cemestre.vista;

import cemestre.modelo.Combinacion;
import cemestre.modelo.Metricas;
import java.awt.Color;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** detalle de la combinación elegida: créditos, métricas y razón si fue rechazada */
public final class PanelDetalle extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String SIN_SELECCION = "Seleccione una combinación para ver su horario";

    private final JLabel titulo = new JLabel(SIN_SELECCION);
    private final JLabel resumen = new JLabel(" ");
    private final JLabel razon = new JLabel(" ");

    public PanelDetalle() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(0xF4, 0xF6, 0xF8));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.AZUL_TEC),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        titulo.setFont(Tema.ENCABEZADO);
        titulo.setForeground(Tema.AZUL_TEC);
        resumen.setFont(Tema.NORMAL);
        resumen.setForeground(Tema.TEXTO);
        razon.setFont(Tema.NEGRITA);
        razon.setForeground(Tema.ROJO_TEC);

        add(titulo);
        add(resumen);
        add(razon);
        limpiar();
    }

    /** escribe el resumen de la combinación y el motivo si fue rechazada */
    public void mostrar(Combinacion combinacion) {
        Metricas metricas = combinacion.metricas();
        titulo.setText("Combinación " + combinacion.id() + " · " + combinacion.estado());
        resumen.setText(String.format(
                "Créditos: %d (%s) · Días: %d · Huecos: %d min · Inicio promedio: %s · Salida promedio: %s",
                combinacion.creditosTotales(), creditosPorCarrera(metricas), metricas.dias(),
                metricas.minutosHueco(), metricas.horaInicioTexto(), metricas.horaSalidaTexto()));
        if (combinacion.esValida()) {
            razon.setText(" ");
        } else {
            razon.setText("Motivo: " + combinacion.razon());
        }
    }

    public void limpiar() {
        titulo.setText(SIN_SELECCION);
        resumen.setText(" ");
        razon.setText(" ");
    }

    // ejemplo: "computadores 4 · fisica 10"
    private static String creditosPorCarrera(Metricas metricas) {
        if (metricas.creditosPorCarrera().isEmpty()) {
            return "sin carreras";
        }
        return metricas.creditosPorCarrera().entrySet().stream()
                .map(entrada -> entrada.getKey() + " " + entrada.getValue())
                .collect(Collectors.joining(" · "));
    }

    // visible para las pruebas de presentación
    String textoResumen() {
        return resumen.getText();
    }

    String textoRazon() {
        return razon.getText();
    }
}
