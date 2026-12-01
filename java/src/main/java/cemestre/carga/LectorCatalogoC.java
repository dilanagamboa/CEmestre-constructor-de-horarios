package cemestre.carga;

import cemestre.carga.CursoLeido.BloqueLeido;
import cemestre.carga.CursoLeido.GrupoLeido;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** lee el catálogo json que genera la etapa 1 (c) para una carrera */
final class LectorCatalogoC {

    // versión del formato que escribe src/export.c
    static final int FORMATO_SOPORTADO = 2;

    List<CursoLeido> leer(Path archivo) throws ErrorCarga {
        String texto;
        try {
            texto = Files.readString(archivo);
        } catch (IOException e) {
            throw ErrorCarga.deLectura(archivo, e);
        }
        if (texto.isBlank()) {
            throw new ErrorCarga(archivo, 0, "el archivo está vacío");
        }
        // el catálogo es un solo objeto en varias líneas: el error lleva la ruta del campo
        Function<String, ErrorCarga> error = mensaje -> new ErrorCarga(archivo, 0, mensaje);
        CamposJson raiz = CamposJson.de(texto, error);
        int formato = raiz.entero("format_version");
        if (formato != FORMATO_SOPORTADO) {
            throw error.apply("format_version " + formato + " no soportado, se esperaba " + FORMATO_SOPORTADO);
        }
        List<CursoLeido> cursos = new ArrayList<>();
        for (CamposJson curso : raiz.objetos("courses")) {
            cursos.add(curso(curso));
        }
        return cursos;
    }

    private static CursoLeido curso(CamposJson campos) throws ErrorCarga {
        List<GrupoLeido> grupos = new ArrayList<>();
        for (CamposJson grupo : campos.objetos("groups")) {
            List<BloqueLeido> bloques = new ArrayList<>();
            for (CamposJson bloque : grupo.objetos("blocks")) {
                bloques.add(new BloqueLeido(bloque.texto("day"), bloque.texto("start"), bloque.texto("end")));
            }
            grupos.add(new GrupoLeido(grupo.entero("number"), bloques));
        }
        return new CursoLeido(campos.texto("career"), campos.texto("code"), campos.texto("name"),
                campos.entero("credits"), grupos);
    }
}
