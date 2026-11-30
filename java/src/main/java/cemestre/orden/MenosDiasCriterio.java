package cemestre.orden;

import cemestre.modelo.Combinacion;

/** primero las combinaciones con menos días distintos en el TEC */
public final class MenosDiasCriterio implements CriterioOrden {

    public static final String NOMBRE = "Menos días en el TEC";

    @Override
    public String nombre() {
        return NOMBRE;
    }

    @Override
    public int comparar(Combinacion a, Combinacion b) {
        int porDias = Integer.compare(a.metricas().dias(), b.metricas().dias());
        return porDias != 0 ? porDias : desempate(a, b);
    }
}
