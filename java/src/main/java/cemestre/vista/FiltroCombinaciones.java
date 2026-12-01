package cemestre.vista;

import cemestre.modelo.Combinacion;

/** filtro del selector de la lista, basado en el estado polimórfico de la combinación */
public enum FiltroCombinaciones {
    TODAS("Todas"),
    VALIDAS("Válidas"),
    RECHAZADAS("Rechazadas");

    private final String etiqueta;

    FiltroCombinaciones(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }

    // la decisión usa esValida(), así el filtro no depende de las subclases
    public boolean incluye(Combinacion combinacion) {
        return switch (this) {
            case TODAS -> true;
            case VALIDAS -> combinacion.esValida();
            case RECHAZADAS -> !combinacion.esValida();
        };
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
