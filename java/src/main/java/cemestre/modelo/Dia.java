package cemestre.modelo;

/** días lectivos, con el código que usa el catálogo de c */
public enum Dia {
    LUNES("MON", "Lunes"),
    MARTES("TUE", "Martes"),
    MIERCOLES("WED", "Miércoles"),
    JUEVES("THU", "Jueves"),
    VIERNES("FRI", "Viernes"),
    SABADO("SAT", "Sábado");

    private final String codigo;
    private final String etiqueta;

    Dia(String codigo, String etiqueta) {
        this.codigo = codigo;
        this.etiqueta = etiqueta;
    }

    // convierte el código del catálogo de c (MON, TUE...) en el día
    public static Dia desdeCodigo(String codigo) {
        for (Dia dia : values()) {
            if (dia.codigo.equals(codigo)) {
                return dia;
            }
        }
        throw new IllegalArgumentException("día desconocido: " + codigo);
    }

    public String etiqueta() {
        return etiqueta;
    }
}
