package cemestre.carga;

import cemestre.carga.RegistroProlog.ParLeido;
import cemestre.modelo.Combinacion;
import cemestre.modelo.FabricaCombinaciones;
import cemestre.modelo.ParCursoGrupo;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** patrón adapter: convierte los registros de prolog y el catálogo de c en combinaciones del modelo */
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
            // cada par de prolog solo trae carrera, código y grupo, el catálogo completa el resto
            List<ParCursoGrupo> pares = new ArrayList<>(registro.pares().size());
            for (ParLeido par : registro.pares()) {
                pares.add(catalogo.resolver(par, origen));
            }
            // un dato que el modelo rechaza (id no positivo, rechazo sin razón) se informa
            // como error de carga y no como una excepción interna de java
            try {
                combinaciones.add(fabrica.crear(registro.id(), pares, registro.cumple(),
                        registro.razon(), registro.razonDescripcion(), registro.creditosTotales()));
            } catch (IllegalArgumentException e) {
                throw new ErrorCarga(origen, 0, "la combinación " + registro.id()
                        + " de prolog tiene datos inválidos: " + e.getMessage());
            }
        }
        return List.copyOf(combinaciones);
    }
}
