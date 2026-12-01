package cemestre.vista;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import cemestre.modelo.Curso;
import cemestre.modelo.Dia;
import cemestre.modelo.Horas;
import cemestre.modelo.ParCursoGrupo;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.util.List;
import java.util.Objects;
import javax.swing.JPanel;

/** horario semanal estilo tec-digital: días en columnas y franjas de media hora en filas */
public final class PanelHorarioSemanal extends JPanel {

    private static final long serialVersionUID = 1L;

    // la grilla va de lunes a sábado y de 7:00 a 21:00 en franjas de 30 minutos
    private static final Dia[] DIAS = Dia.values();
    private static final int HORA_INICIO = 7 * 60;
    private static final int HORA_FIN = 21 * 60;
    private static final int MINUTOS_FRANJA = 30;
    private static final int ANCHO_HORAS = 60;
    private static final int ALTO_ENCABEZADO = 36;
    private static final int MARGEN_INFERIOR = 12;
    private static final int MARGEN_BLOQUE = 3;
    private static final int RELLENO_TEXTO = 5;
    private static final Stroke PUNTEADA =
            new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1, new float[] {2, 2}, 0);

    // transient: los componentes swing son serializables y el modelo no
    private transient Combinacion combinacion;

    public PanelHorarioSemanal() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(ANCHO_HORAS + DIAS.length * 150, ALTO_ENCABEZADO + 28 * 22 + MARGEN_INFERIOR));
    }

    public void mostrar(Combinacion combinacion) {
        this.combinacion = Objects.requireNonNull(combinacion, "combinacion");
        repaint();
    }

    public void limpiar() {
        combinacion = null;
        repaint();
    }

    // área de un bloque con el tamaño actual del panel, la usan el dibujo y las pruebas
    Rectangle rectanguloDe(BloqueHorario bloque) {
        int columna = bloque.dia().ordinal();
        int x = xDe(columna) + MARGEN_BLOQUE;
        int y = yDe(bloque.inicio());
        return new Rectangle(x, y, xDe(columna + 1) - MARGEN_BLOQUE - x, yDe(bloque.fin()) - y);
    }

    // se dibuja la grilla y, si hay una combinación elegida, sus bloques encima
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            dibujarFranjas(g2);
            dibujarDias(g2);
            if (combinacion != null) {
                dibujarBloques(g2);
            }
        } finally {
            g2.dispose();
        }
    }

    // línea continua en cada hora con su etiqueta y punteada en cada media hora
    private void dibujarFranjas(Graphics2D g2) {
        g2.setFont(Tema.NEGRITA);
        int ascenso = g2.getFontMetrics().getAscent();
        Stroke continua = g2.getStroke();
        for (int minutos = HORA_INICIO; minutos <= HORA_FIN; minutos += MINUTOS_FRANJA) {
            int y = yDe(minutos);
            boolean enPunto = minutos % 60 == 0;
            if (enPunto) {
                g2.setColor(Tema.TEXTO);
                g2.drawString(Horas.aTexto(minutos), 8, y + ascenso / 2);
            }
            g2.setColor(enPunto ? Tema.LINEA_HORA : Tema.LINEA_MEDIA_HORA);
            g2.setStroke(enPunto ? continua : PUNTEADA);
            g2.drawLine(ANCHO_HORAS, y, getWidth(), y);
        }
        g2.setStroke(continua);
    }

    // nombre de cada día centrado en su columna y líneas verticales entre días
    private void dibujarDias(Graphics2D g2) {
        g2.setFont(Tema.ENCABEZADO);
        FontMetrics metricas = g2.getFontMetrics();
        for (int columna = 0; columna < DIAS.length; columna++) {
            String etiqueta = DIAS[columna].etiqueta();
            int centro = (xDe(columna) + xDe(columna + 1)) / 2;
            g2.setColor(Tema.TEXTO);
            g2.drawString(etiqueta, centro - metricas.stringWidth(etiqueta) / 2,
                    (ALTO_ENCABEZADO + metricas.getAscent()) / 2);
            g2.setColor(Tema.LINEA_HORA);
            g2.drawLine(xDe(columna), ALTO_ENCABEZADO, xDe(columna), yDe(HORA_FIN));
        }
        g2.drawLine(xDe(DIAS.length) - 1, ALTO_ENCABEZADO, xDe(DIAS.length) - 1, yDe(HORA_FIN));
    }

    // el color de cada curso es el mismo que usa la leyenda
    private void dibujarBloques(Graphics2D g2) {
        List<ParCursoGrupo> pares = combinacion.pares();
        for (int i = 0; i < pares.size(); i++) {
            Color color = Tema.colorDeCurso(i);
            for (BloqueHorario bloque : pares.get(i).grupo().bloques()) {
                dibujarBloque(g2, rectanguloDe(bloque), color, pares.get(i));
            }
        }
    }

    // código, nombre y grupo dentro del bloque, lo que no cabe se recorta
    private static void dibujarBloque(Graphics2D g2, Rectangle area, Color color, ParCursoGrupo par) {
        g2.setColor(color);
        g2.fillRect(area.x, area.y, area.width, area.height);
        g2.setColor(color.darker());
        g2.drawRect(area.x, area.y, area.width - 1, area.height - 1);

        Graphics2D texto = (Graphics2D) g2.create(area.x, area.y, area.width, area.height);
        try {
            Curso curso = par.curso();
            texto.setColor(Tema.TEXTO);
            int y = RELLENO_TEXTO;
            y = escribir(texto, curso.codigo(), y, true);
            y = escribir(texto, curso.nombre(), y, false);
            escribir(texto, "Grupo " + par.grupo().numero(), y, false);
        } finally {
            texto.dispose();
        }
    }

    // escribe una línea y devuelve la altura donde empieza la siguiente
    private static int escribir(Graphics2D g2, String linea, int y, boolean negrita) {
        g2.setFont(negrita ? Tema.NEGRITA : Tema.NORMAL);
        FontMetrics metricas = g2.getFontMetrics();
        g2.drawString(linea, RELLENO_TEXTO, y + metricas.getAscent());
        return y + metricas.getHeight();
    }

    // convierten columna y minutos a pixeles según el tamaño actual del panel
    private int xDe(int columna) {
        return ANCHO_HORAS + (getWidth() - ANCHO_HORAS) * columna / DIAS.length;
    }

    private int yDe(int minutos) {
        int alto = getHeight() - ALTO_ENCABEZADO - MARGEN_INFERIOR;
        return ALTO_ENCABEZADO + alto * (minutos - HORA_INICIO) / (HORA_FIN - HORA_INICIO);
    }
}
