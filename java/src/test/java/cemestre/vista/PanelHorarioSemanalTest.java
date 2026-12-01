package cemestre.vista;

import static cemestre.DatosPrueba.combinacion272;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import cemestre.modelo.ParCursoGrupo;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** pruebas de la ubicación de cada bloque en la grilla del horario semanal */
class PanelHorarioSemanalTest {

    private final PanelHorarioSemanal panel = new PanelHorarioSemanal();
    private final Combinacion combinacion = combinacion272();

    @BeforeEach
    void dimensionar() {
        panel.setSize(panel.getPreferredSize());
    }

    @Test
    void cadaBloqueSePintaConElColorDeSuCurso() {
        panel.mostrar(combinacion);
        BufferedImage imagen = pintar();

        List<ParCursoGrupo> pares = combinacion.pares();
        for (int i = 0; i < pares.size(); i++) {
            for (BloqueHorario bloque : pares.get(i).grupo().bloques()) {
                assertEquals(Tema.colorDeCurso(i).getRGB(), colorInterior(imagen, panel.rectanguloDe(bloque)));
            }
        }
    }

    @Test
    void ubicaLosBloquesSegunDiaYHora() {
        // ma2104: martes y jueves de 09:30 a 11:20; fi1102: martes de 18:00 a 19:50
        List<BloqueHorario> calculo = combinacion.pares().get(1).grupo().bloques();
        Rectangle martes = panel.rectanguloDe(calculo.get(0));
        Rectangle jueves = panel.rectanguloDe(calculo.get(1));
        Rectangle noche = panel.rectanguloDe(combinacion.pares().get(0).grupo().bloques().get(0));

        assertTrue(jueves.x > martes.x, "el jueves va a la derecha del martes");
        assertEquals(martes.y, jueves.y, "misma hora, misma altura");
        assertEquals(martes.height, noche.height, "misma duración, misma altura");
        assertTrue(noche.y > martes.y, "la clase de la noche va más abajo");
    }

    @Test
    void sinCombinacionNoHayBloques() {
        panel.mostrar(combinacion);
        panel.limpiar();
        Rectangle area = panel.rectanguloDe(combinacion.pares().get(0).grupo().bloques().get(0));
        assertEquals(Color.WHITE.getRGB(), colorInterior(pintar(), area));
    }

    @Test
    void guardaUnaImagenParaRevisarloAOjo() throws IOException {
        panel.mostrar(combinacion);
        Path destino = Path.of("target", "horario-prueba.png");
        Files.createDirectories(destino.getParent());
        assertTrue(ImageIO.write(pintar(), "png", destino.toFile()));
    }

    private BufferedImage pintar() {
        BufferedImage imagen = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = imagen.createGraphics();
        try {
            panel.paint(g2);
        } finally {
            g2.dispose();
        }
        return imagen;
    }

    // esquina inferior derecha del bloque, lejos del texto y del borde
    private static int colorInterior(BufferedImage imagen, Rectangle area) {
        return imagen.getRGB(area.x + area.width - 4, area.y + area.height - 4);
    }
}
