package cemestre.carga;

import java.net.URISyntaxException;
import java.nio.file.Path;

// rutas de los archivos de prueba en src/test/resources/carga 

final class Recursos {

    private Recursos() {
    }

    static Path ruta(String nombre) {
        try {
            return Path.of(Recursos.class.getResource("/carga/" + nombre).toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }
}
