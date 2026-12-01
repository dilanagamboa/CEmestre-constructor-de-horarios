package cemestre.carga;

import cemestre.modelo.Combinacion;
import java.util.List;

/** interfaz objetivo del adapter: lo único que conoce quien pide las combinaciones */
public interface FuenteCombinaciones {

    List<Combinacion> combinaciones() throws ErrorCarga;
}
