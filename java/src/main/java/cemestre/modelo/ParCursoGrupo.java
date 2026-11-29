package cemestre.modelo;

import java.util.Objects;

/** curso elegido en una combinación junto con el grupo asignado */
public final class ParCursoGrupo {

    private final Curso curso;
    private final Grupo grupo;

    public ParCursoGrupo(Curso curso, Grupo grupo) {
        this.curso = Objects.requireNonNull(curso, "curso");
        this.grupo = Objects.requireNonNull(grupo, "grupo");
    }

    public Curso curso() {
        return curso;
    }

    public Grupo grupo() {
        return grupo;
    }
}
