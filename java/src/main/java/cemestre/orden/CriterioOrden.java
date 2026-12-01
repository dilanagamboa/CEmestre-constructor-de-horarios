package cemestre.orden;

import cemestre.modelo.Combinacion;
import java.util.Comparator;

/** criterio intercambiable del patrón strategy para ordenar combinaciones */
public interface CriterioOrden {

    // texto que se muestra en el selector de la interfaz
    String nombre();

    // negativo si a va antes que b, igual que un Comparator
    int comparar(Combinacion a, Combinacion b);

    // permite usar el criterio directamente en sort y en los streams
    default Comparator<Combinacion> comparador() {
        return this::comparar;
    }

    // ante un empate en la métrica se ordena por id para que el orden sea estable
    default int desempate(Combinacion a, Combinacion b) {
        return Integer.compare(a.id(), b.id());
    }
}
