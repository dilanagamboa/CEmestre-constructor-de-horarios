package cemestre.orden;

import cemestre.modelo.Combinacion;

/** criterio del grupo: primero las combinaciones que terminan más temprano en promedio */
public final class HoraSalidaCriterio implements CriterioOrden {

    public static final String NOMBRE = "Hora promedio de salida";

    @Override
    public String nombre() {
        return NOMBRE;
    }

    @Override
    public int comparar(Combinacion a, Combinacion b) {
        int porSalida = Double.compare(a.metricas().minutosSalidaPromedio(), b.metricas().minutosSalidaPromedio());
        return porSalida != 0 ? porSalida : desempate(a, b);
    }
}
