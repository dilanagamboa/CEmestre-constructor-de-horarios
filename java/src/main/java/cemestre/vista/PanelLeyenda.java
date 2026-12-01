package cemestre.vista;

import cemestre.modelo.Combinacion;
import cemestre.modelo.Curso;
import cemestre.modelo.ParCursoGrupo;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/** leyenda de colores por curso y aviso de la razón cuando la combinación es rechazada */
public final class PanelLeyenda extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JPanel contenido = new JPanel();
    private final JLabel razon = new JLabel(" ");

    public PanelLeyenda() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(250, 0));
        setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Tema.LINEA_HORA));

        JLabel titulo = new JLabel("Cursos");
        titulo.setFont(Tema.ENCABEZADO);
        titulo.setForeground(Tema.AZUL_TEC);
        titulo.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        add(titulo, BorderLayout.NORTH);

        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(Color.WHITE);
        contenido.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        JScrollPane desplazamiento = new JScrollPane(contenido);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.getViewport().setBackground(Color.WHITE);
        add(desplazamiento, BorderLayout.CENTER);

        razon.setFont(Tema.NEGRITA);
        razon.setForeground(Tema.ROJO_TEC);
        razon.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        add(razon, BorderLayout.SOUTH);
    }

    /** una fila por curso con su color, y la razón al pie si la combinación fue rechazada */
    public void mostrar(Combinacion combinacion) {
        contenido.removeAll();
        List<ParCursoGrupo> pares = combinacion.pares();
        for (int i = 0; i < pares.size(); i++) {
            contenido.add(fila(i, pares.get(i)));
            contenido.add(Box.createVerticalStrut(6));
        }
        if (combinacion.esValida()) {
            razon.setText(" ");
        } else {
            razon.setText("<html><b>Rechazada:</b> " + Html.escapar(combinacion.razon()) + "</html>");
        }
        contenido.revalidate();
        contenido.repaint();
    }

    public void limpiar() {
        contenido.removeAll();
        razon.setText(" ");
        contenido.revalidate();
        contenido.repaint();
    }

    // cuadro de color del curso y su código, nombre y grupo
    private static JPanel fila(int indice, ParCursoGrupo par) {
        Curso curso = par.curso();
        JPanel fila = new JPanel(new BorderLayout(8, 0));
        fila.setBackground(Color.WHITE);

        JLabel color = new JLabel();
        color.setOpaque(true);
        color.setBackground(Tema.colorDeCurso(indice));
        color.setPreferredSize(new Dimension(14, 14));

        JLabel texto = new JLabel("<html><b>" + Html.escapar(curso.codigo()) + "</b><br>"
                + Html.escapar(curso.nombre()) + "<br>Grupo " + par.grupo().numero() + "</html>");
        texto.setFont(Tema.NORMAL);
        texto.setForeground(Tema.TEXTO);

        fila.add(color, BorderLayout.WEST);
        fila.add(texto, BorderLayout.CENTER);
        return fila;
    }
}
