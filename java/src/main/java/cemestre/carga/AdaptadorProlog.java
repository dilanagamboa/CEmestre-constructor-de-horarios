package cemestre.carga;

import cemestre.carga.RegistroProlog.ParLeido;
import cemestre.modelo.Combinacion;
import cemestre.modelo.FabricaCombinaciones;
import cemestre.modelo.ParCursoGrupo;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** adapta los registros de prolog y el catálogo de c al modelo del dominio */
public final class AdaptadorProlog implements FuenteCombinaciones {

    private final List<RegistroProlog> registros;
    private final CatalogoCursos catalogo;
    private final FabricaCombinaciones fabrica;
    private final Path origen;

    AdaptadorProlog(List<RegistroProlog> registros, CatalogoCursos catalogo,
                    FabricaCombinaciones fabrica, Path origen) {
        this.registros = List.copyOf(Objects.requireNonNull(registros, "registros"));
        this.catalogo = Objects.requireNonNull(catalogo, "catalogo");
        this.fabrica = Objects.requireNonNull(fabrica, "fabrica");
        this.origen = Objects.requireNonNull(origen, "origen");
    }

    @Override
    public List<Combinacion> combinaciones() throws ErrorCarga {
        List<Combinacion> combinaciones = new ArrayList<>(registros.size());
        for (RegistroProlog registro : registros) {
            List<ParCursoGrupo> pares = new ArrayList<>(registro.pares().size());
            for (ParLeido par : registro.pares()) {
                pares.add(catalogo.resolver(par, origen));
            }
            combinaciones.add(fabrica.crear(registro.id(), pares, registro.cumple(),
                    registro.razon(), registro.razonDescripcion(), registro.creditosTotales()));
        }
        return List.copyOf(combinaciones);
    }
}
