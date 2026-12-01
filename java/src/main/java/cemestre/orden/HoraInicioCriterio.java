package cemestre.orden;

import cemestre.modelo.Combinacion;

/** primero las combinaciones cuya hora promedio de inicio es más temprana */
public final class HoraInicioCriterio implements CriterioOrden {

    public static final String NOMBRE = "Hora promedio de inicio";

    @Override
    public String nombre() {
        return NOMBRE;
    }

    @Override
    public int comparar(Combinacion a, Combinacion b) {
        int porInicio = Double.compare(a.metricas().minutosInicioPromedio(), b.metricas().minutosInicioPromedio());
        return porInicio != 0 ? porInicio : desempate(a, b);
    }
}
