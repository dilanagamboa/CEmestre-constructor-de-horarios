package cemestre.modelo;

import java.util.List;

/**
 * combinación evaluada por prolog. las subclases definen estado, razón y
 * descripción, así la vista nunca pregunta el tipo con instanceof
 */

public abstract class Combinacion {

    private final int id;
    private final List<ParCursoGrupo> pares;
    private final int creditosTotales;

    protected Combinacion(int id, List<ParCursoGrupo> pares, int creditosTotales) {
        this.id = Validar.positivo(id, "id");
        this.pares = Validar.listaNoVacia(pares, "pares");
        this.creditosTotales = Validar.noNegativo(creditosTotales, "creditosTotales");
    }

    public final int id() {
        return id;
    }

    public final List<ParCursoGrupo> pares() {
        return pares;
    }

    // viene de prolog, no se recalcula
    public final int creditosTotales() {
        return creditosTotales;
    }

    public abstract String estado();

    // vacía cuando la combinación es válida
    public abstract String razon();

    public abstract String descripcion();

    // parte común de la descripción de ambas subclases
    protected final String encabezado() {
        return "Combinación " + id + " · " + estado();
    }
}
