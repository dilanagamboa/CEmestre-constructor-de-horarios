package cemestre.modelo;

import java.util.List;

/** combinación que cumple todas las reglas de la política */

public final class CombinacionValida extends Combinacion {

    public CombinacionValida(int id, List<ParCursoGrupo> pares, int creditosTotales) {
        super(id, pares, creditosTotales);
    }

    @Override
    public String estado() {
        return "Válida";
    }

    @Override
    public String razon() {
        return "";
    }

    @Override
    public String descripcion() {
        return encabezado();
    }
}
