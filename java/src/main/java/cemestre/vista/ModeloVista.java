package cemestre.vista;

import cemestre.modelo.Combinacion;
import cemestre.orden.CriterioOrden;
import cemestre.orden.FabricaCriterios;
import java.util.List;
import java.util.Objects;

/**
 * estado de presentación de la lista: conserva todas las combinaciones y
 * calcula una vista filtrada y ordenada sin modificar el modelo.
 */
public final class ModeloVista {

    private final FabricaCriterios fabrica = new FabricaCriterios();

    private List<Combinacion> todas = List.of();
    private FiltroCombinaciones filtro = FiltroCombinaciones.TODAS;
    private CriterioOrden criterio = fabrica.predeterminado();

    public void setCombinaciones(List<Combinacion> nuevas) {
        todas = List.copyOf(Objects.requireNonNull(nuevas, "combinaciones"));
    }

    public void setFiltro(FiltroCombinaciones nuevo) {
        filtro = Objects.requireNonNull(nuevo, "filtro");
    }

    public void setCriterio(CriterioOrden nuevo) {
        criterio = Objects.requireNonNull(nuevo, "criterio");
    }

    public List<Combinacion> todas() {
        return todas;
    }

    public FiltroCombinaciones filtro() {
        return filtro;
    }

    public CriterioOrden criterio() {
        return criterio;
    }

    public List<CriterioOrden> criteriosDisponibles() {
        return fabrica.disponibles();
    }

    public List<Combinacion> visibles() {
        return todas.stream()
                .filter(filtro::incluye)
                .sorted(criterio.comparador())
                .toList();
    }

    public int total() {
        return todas.size();
    }

    public int cantidadValidas() {
        return (int) todas.stream().filter(Combinacion::esValida).count();
    }

    public int cantidadRechazadas() {
        return total() - cantidadValidas();
    }
}
