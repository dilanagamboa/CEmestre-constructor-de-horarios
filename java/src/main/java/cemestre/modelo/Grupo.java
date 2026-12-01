package cemestre.modelo;

import java.util.List;

/** grupo de un curso con sus bloques de horario */
public final class Grupo {

    private final int numero;
    private final List<BloqueHorario> bloques;

    public Grupo(int numero, List<BloqueHorario> bloques) {
        this.numero = Validar.positivo(numero, "numero");
        this.bloques = Validar.listaNoVacia(bloques, "bloques");
    }

    public int numero() {
        return numero;
    }

    public List<BloqueHorario> bloques() {
        return bloques;
    }
}
