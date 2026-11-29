package cemestre.modelo;

import java.util.Objects;

/** franja de clase en un día, con inicio y fin en minutos desde las 00:00 */
public final class BloqueHorario {

    private final Dia dia;
    private final int inicio;
    private final int fin;

    public BloqueHorario(Dia dia, int inicio, int fin) {
        if (inicio < 0 || fin > Horas.MINUTOS_DIA || inicio >= fin) {
            throw new IllegalArgumentException("bloque inválido: " + inicio + "-" + fin);
        }
        this.dia = Objects.requireNonNull(dia, "dia");
        this.inicio = inicio;
        this.fin = fin;
    }

    public Dia dia() {
        return dia;
    }

    public int inicio() {
        return inicio;
    }

    public int fin() {
        return fin;
    }
}
