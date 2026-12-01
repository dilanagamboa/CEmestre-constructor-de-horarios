package cemestre.carga;

import static cemestre.carga.Recursos.ruta;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cemestre.carga.RegistroProlog.ParLeido;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** pruebas del lector de prolog con archivos válidos, vacíos y corruptos */
class LectorResultadosPrologTest {

    private final LectorResultadosProlog lector = new LectorResultadosProlog();

    @Test
    void leeValidasYRechazadasIgnorandoLineasEnBlanco() throws ErrorCarga {
        List<RegistroProlog> registros = lector.leer(ruta("prolog_valido.jsonl"));

        assertEquals(2, registros.size());
        RegistroProlog valida = registros.get(0);
        assertEquals(21, valida.id());
        assertTrue(valida.cumple());
        assertEquals("", valida.razonDescripcion());
        assertEquals(new ParLeido("computadores", "MA2104", 1), valida.pares().get(0));

        RegistroProlog rechazada = registros.get(1);
        assertFalse(rechazada.cumple());
        assertEquals("incompatibilidad", rechazada.razon());
        assertEquals("Cursos incompatibles", rechazada.razonDescripcion());
        assertEquals(6, rechazada.creditosTotales());
    }

    @Test
    void archivoInexistente(@TempDir Path carpeta) {
        ErrorCarga error = assertThrows(ErrorCarga.class, () -> lector.leer(carpeta.resolve("no.jsonl")));
        assertTrue(error.getMessage().contains("no existe"));
    }

    @Test
    void archivoVacio() {
        ErrorCarga error = assertThrows(ErrorCarga.class, () -> lector.leer(ruta("prolog_vacio.jsonl")));
        assertTrue(error.getMessage().contains("vacío"));
    }

    @Test
    void lineaCorruptaIndicaSuNumero() {
        ErrorCarga error = assertThrows(ErrorCarga.class, () -> lector.leer(ruta("prolog_linea_corrupta.jsonl")));
        assertEquals(2, error.linea());
        assertTrue(error.getMessage().contains("json corrupto"));
    }

    @Test
    void campoFaltanteIndicaLineaYRuta() {
        ErrorCarga error = assertThrows(ErrorCarga.class, () -> lector.leer(ruta("prolog_campo_faltante.jsonl")));
        assertEquals(2, error.linea());
        assertTrue(error.getMessage().contains("'cursos[0].grupo'"));
    }
}
