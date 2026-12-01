package cemestre.modelo;

import java.util.List;

/** patrón factory: elige la subclase de combinación según el veredicto de prolog */
public final class FabricaCombinaciones {

    public Combinacion crear(int id, List<ParCursoGrupo> pares, boolean cumple,
                             String razon, String razonDescripcion, int creditosTotales) {
        if (cumple) {
            return new CombinacionValida(id, pares, creditosTotales);
        }
        return new CombinacionRechazada(id, pares, creditosTotales, razon, razonDescripcion);
    }
}
