package cemestre.vista;

import cemestre.modelo.Combinacion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

// encabezado arriba, lista de combinaciones a la izquierda, horario al centro y barra de detalle abajo

public final class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String SIN_SELECCION = "Seleccione una combinación para ver su horario";

    private final DefaultListModel<Combinacion> combinaciones = new DefaultListModel<>();
    private final JList<Combinacion> lista = new JList<>(combinaciones);
    private final PanelHorarioSemanal horario = new PanelHorarioSemanal();
    private final JLabel detalle = new JLabel(SIN_SELECCION, SwingConstants.CENTER);

    public VentanaPrincipal() {
        super("CEmestre - Constructor de horarios");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        add(encabezado(), BorderLayout.NORTH);
        add(panelLista(), BorderLayout.WEST);
        add(horario, BorderLayout.CENTER);
        add(barraDetalle(), BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    public void mostrarCombinaciones(List<Combinacion> nuevas) {
        combinaciones.clear();
        combinaciones.addAll(nuevas);
        if (!combinaciones.isEmpty()) {
            lista.setSelectedIndex(0);
        }
    }

    private void mostrarSeleccion() {
        Combinacion elegida = lista.getSelectedValue();
        if (elegida == null) {
            horario.limpiar();
            detalle.setText(SIN_SELECCION);
        } else {
            horario.mostrar(elegida);
            detalle.setText(elegida.descripcion() + " · " + elegida.creditosTotales() + " créditos");
        }
    }

    // barra azul con franja roja inferior, como el encabezado del tec-digital
    private static JComponent encabezado() {
        JLabel titulo = new JLabel("CEmestre · Sistema de horarios");
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Color.WHITE);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Tema.AZUL_TEC);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, Tema.ROJO_TEC),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        barra.add(titulo, BorderLayout.WEST);
        return barra;
    }

    private JComponent panelLista() {
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFont(Tema.NORMAL);
        lista.setCellRenderer(new RenderCombinacion());
        lista.addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                mostrarSeleccion();
            }
        });
        JLabel titulo = new JLabel("Combinaciones");
        titulo.setFont(Tema.ENCABEZADO);
        titulo.setForeground(Tema.AZUL_TEC);
        titulo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, Tema.AZUL_TEC),
                BorderFactory.createEmptyBorder(8, 8, 6, 8)));
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(titulo, BorderLayout.NORTH);
        panel.add(new JScrollPane(lista), BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(340, 0));
        return panel;
    }

    // barra gris inferior
    private JComponent barraDetalle() {
        detalle.setOpaque(true);
        detalle.setBackground(Tema.GRIS_BARRA);
        detalle.setForeground(Color.WHITE);
        detalle.setFont(Tema.ENCABEZADO);
        detalle.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        return detalle;
    }

    // cada fila muestra la descripción polimórfica de su combinación
    private static final class RenderCombinacion extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                      boolean seleccionada, boolean enfoque) {
            String texto = ((Combinacion) valor).descripcion();
            JLabel fila = (JLabel) super.getListCellRendererComponent(lista, texto, indice, seleccionada, enfoque);
            fila.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            return fila;
        }
    }
}
