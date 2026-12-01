package cemestre.orden;

import java.util.List;
import java.util.Objects;

/** patrón factory: entrega los criterios por nombre, así la interfaz no conoce sus clases */
public final class FabricaCriterios {

    // agregar un criterio es crear su clase y registrarla en esta lista
    private final List<CriterioOrden> criterios = List.of(
            new MenosDiasCriterio(),
            new MenosHuecosCriterio(),
            new HoraInicioCriterio(),
            new HoraSalidaCriterio());

    public List<CriterioOrden> disponibles() {
        return criterios;
    }

    public CriterioOrden predeterminado() {
        return criterios.get(0);
    }

    public CriterioOrden porNombre(String nombre) {
        Objects.requireNonNull(nombre, "nombre");
        for (CriterioOrden criterio : criterios) {
            if (criterio.nombre().equals(nombre)) {
                return criterio;
            }
        }
        throw new IllegalArgumentException("criterio de orden desconocido: " + nombre);
    }
}
