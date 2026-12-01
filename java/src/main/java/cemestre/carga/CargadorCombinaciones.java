package cemestre.carga;

import cemestre.modelo.Combinacion;
import cemestre.modelo.FabricaCombinaciones;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** une el lector de prolog, los catálogos de c y el adaptador en una sola carga */
public final class CargadorCombinaciones {

    public List<Combinacion> cargar(Path resultados, List<Path> catalogos) throws ErrorCarga {
        Objects.requireNonNull(resultados, "resultados");
        Objects.requireNonNull(catalogos, "catalogos");
        if (catalogos.isEmpty()) {
            throw new ErrorCarga(resultados, 0, "no se indicó ningún catálogo de c para cruzar los cursos");
        }

        // primero se leen los dos tipos de archivo y luego el adaptador los cruza
        List<RegistroProlog> registros = new LectorResultadosProlog().leer(resultados);
        List<CursoLeido> cursos = new ArrayList<>();
        for (Path catalogo : catalogos) {
            cursos.addAll(new LectorCatalogoC().leer(catalogo));
        }

        FuenteCombinaciones fuente = new AdaptadorProlog(registros, CatalogoCursos.de(cursos),
                new FabricaCombinaciones(), resultados);
        return fuente.combinaciones();
    }
}
