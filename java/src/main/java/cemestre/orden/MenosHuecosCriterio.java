package cemestre.orden;

import cemestre.modelo.Combinacion;

/** primero las combinaciones con menos minutos libres entre bloques del mismo día */
public final class MenosHuecosCriterio implements CriterioOrden {

    public static final String NOMBRE = "Menos huecos";

    @Override
    public String nombre() {
        return NOMBRE;
    }

    @Override
    public int comparar(Combinacion a, Combinacion b) {
        int porHuecos = Integer.compare(a.metricas().minutosHueco(), b.metricas().minutosHueco());
        return porHuecos != 0 ? porHuecos : desempate(a, b);
    }
}
