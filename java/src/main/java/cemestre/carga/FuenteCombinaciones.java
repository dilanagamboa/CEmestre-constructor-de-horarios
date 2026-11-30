package cemestre.carga;

import cemestre.modelo.Combinacion;
import java.util.List;

/** contrato que consume la aplicación y que implementa el adaptador de prolog */
public interface FuenteCombinaciones {

    List<Combinacion> combinaciones() throws ErrorCarga;
}
