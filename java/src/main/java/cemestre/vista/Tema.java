package cemestre.vista;

import java.awt.Color;
import java.awt.Font;
import java.util.List;

/** colores y fuentes de la interfaz, con la paleta del tec-digital */
final class Tema {

    static final Color AZUL_TEC = new Color(0x00, 0x46, 0x7F);
    static final Color ROJO_TEC = new Color(0xF4, 0x5B, 0x5B);
    static final Color GRIS_BARRA = new Color(0xB0, 0xB0, 0xB0);
    static final Color LINEA_HORA = new Color(0xA0, 0xA0, 0xA0);
    static final Color LINEA_MEDIA_HORA = new Color(0xC8, 0xC8, 0xC8);
    static final Color TEXTO = new Color(0x33, 0x33, 0x33);
    static final Color VERDE = new Color(0x2E, 0x7D, 0x32);
    static final Color FONDO_VALIDA = new Color(0xEC, 0xF7, 0xEC);
    static final Color FONDO_RECHAZADA = new Color(0xFD, 0xEC, 0xEA);

    static final Font TITULO = new Font(Font.SANS_SERIF, Font.BOLD, 18);
    static final Font ENCABEZADO = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    static final Font NORMAL = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    static final Font NEGRITA = NORMAL.deriveFont(Font.BOLD);

    // un color pastel por curso, en el orden en que vienen en la combinación
    private static final List<Color> CURSOS = List.of(
            new Color(0xA8, 0xD5, 0xF2), new Color(0xB9, 0xE4, 0xB4), new Color(0xFF, 0xD6, 0x99),
            new Color(0xF4, 0xB6, 0xC2), new Color(0xD3, 0xC4, 0xEE), new Color(0xF9, 0xE7, 0x9F),
            new Color(0xA6, 0xE3, 0xD9), new Color(0xE8, 0xC1, 0xA0));

    private Tema() {
    }

    static Color colorDeCurso(int indice) {
        return CURSOS.get(indice % CURSOS.size());
    }
}
