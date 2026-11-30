package cemestre.orden;

import cemestre.modelo.Combinacion;
import java.util.Comparator;

/** criterio intercambiable del patrón strategy para ordenar combinaciones */
public interface CriterioOrden {

    String nombre();

    int comparar(Combinacion a, Combinacion b);

    default Comparator<Combinacion> comparador() {
        return this::comparar;
    }

    // las implementaciones comparan su métrica y desempatan por id
    default int desempate(Combinacion a, Combinacion b) {
        return Integer.compare(a.id(), b.id());
    }
}
