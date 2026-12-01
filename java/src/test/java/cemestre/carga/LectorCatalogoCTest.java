package cemestre.carga;

import static cemestre.carga.Recursos.ruta;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cemestre.carga.CursoLeido.BloqueLeido;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** pruebas del lector del catálogo de c con archivos válidos e inválidos */
class LectorCatalogoCTest {

    private final LectorCatalogoC lector = new LectorCatalogoC();

    @Test
    void leeCursosGruposYBloques() throws ErrorCarga {
        List<CursoLeido> cursos = lector.leer(ruta("catalogo_valido.json"));

        assertEquals(2, cursos.size());
        CursoLeido fisica = cursos.get(0);
        assertEquals("fisica", fisica.carrera());
        assertEquals("FI1102", fisica.codigo());
        assertEquals("Fisica general II", fisica.nombre());
        assertEquals(3, fisica.creditos());
        assertEquals(4, fisica.grupos().get(0).numero());
        assertEquals(new BloqueLeido("TUE", "09:30", "11:20"), fisica.grupos().get(0).bloques().get(0));
        // un curso sin grupos abiertos es válido en el catálogo de c
        assertTrue(cursos.get(1).grupos().isEmpty());
    }

    @Test
    void leeLosCatalogosRealesDelRepositorio() throws ErrorCarga {
        // mvn corre desde java/, así que data/ está un nivel arriba
        assertEquals(53, lector.leer(Path.of("../data/salida_computadores.json")).size());
        assertEquals(52, lector.leer(Path.of("../data/salida_fisica.json")).size());
    }

    @Test
    void archivoInexistente(@TempDir Path carpeta) {
        ErrorCarga error = assertThrows(ErrorCarga.class, () -> lector.leer(carpeta.resolve("no.json")));
        assertTrue(error.getMessage().contains("no existe"));
    }

    @Test
    void archivoVacio() {
        ErrorCarga error = assertThrows(ErrorCarga.class, () -> lector.leer(ruta("catalogo_vacio.json")));
        assertTrue(error.getMessage().contains("vacío"));
    }

    @Test
    void jsonCorrupto() {
        ErrorCarga error = assertThrows(ErrorCarga.class, () -> lector.leer(ruta("catalogo_corrupto.json")));
        assertTrue(error.getMessage().contains("json corrupto"));
    }

    @Test
    void campoFaltanteIndicaSuRuta() {
        ErrorCarga error = assertThrows(ErrorCarga.class, () -> lector.leer(ruta("catalogo_campo_faltante.json")));
        assertTrue(error.getMessage().contains("'courses[0].groups[0].blocks[0].start'"));
    }

    @Test
    void formatoNoSoportado() {
        ErrorCarga error = assertThrows(ErrorCarga.class, () -> lector.leer(ruta("catalogo_formato_viejo.json")));
        assertTrue(error.getMessage().contains("format_version 1"));
    }
}
