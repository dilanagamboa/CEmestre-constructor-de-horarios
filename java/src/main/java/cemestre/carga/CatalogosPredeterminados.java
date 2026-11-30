package cemestre.carga;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** busca los catálogos de c junto a la carpeta data/, corra desde la raíz o desde java/ */
public final class CatalogosPredeterminados {

    private static final List<String> NOMBRES =
            List.of("salida_computadores.json", "salida_fisica.json");

    private CatalogosPredeterminados() {
    }

    public static List<Path> buscar() {
        Path base = Files.isDirectory(Path.of("data")) ? Path.of("data") : Path.of("../data");
        List<Path> rutas = new ArrayList<>();
        for (String nombre : NOMBRES) {
            Path ruta = base.resolve(nombre);
            if (Files.isRegularFile(ruta)) {
                rutas.add(ruta);
            }
        }
        return rutas;
    }
}
