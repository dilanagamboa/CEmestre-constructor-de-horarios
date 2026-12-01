package cemestre.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** pruebas de validación de cursos, grupos y pares curso-grupo */
class CursoGrupoTest {

    private static final BloqueHorario BLOQUE = new BloqueHorario(Dia.LUNES, 450, 560);

    @Test
    void cursoGuardaSusDatos() {
        Curso curso = new Curso("fisica", "FI1102", "Fisica general II", 3);
        assertEquals("fisica", curso.carrera());
        assertEquals("FI1102", curso.codigo());
        assertEquals("Fisica general II", curso.nombre());
        assertEquals(3, curso.creditos());
    }

    @Test
    void cursoRechazaDatosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> new Curso(" ", "FI1102", "Fisica", 3));
        assertThrows(IllegalArgumentException.class, () -> new Curso("fisica", "FI1102", "Fisica", -1));
        assertThrows(NullPointerException.class, () -> new Curso("fisica", null, "Fisica", 3));
    }

    @Test
    void grupoCopiaSusBloquesYNoPermiteModificarlos() {
        List<BloqueHorario> original = new ArrayList<>(List.of(BLOQUE));
        Grupo grupo = new Grupo(2, original);
        original.clear();

        assertEquals(1, grupo.bloques().size());
        assertThrows(UnsupportedOperationException.class, () -> grupo.bloques().add(BLOQUE));
    }

    @Test
    void grupoRechazaNumeroOBloquesInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> new Grupo(0, List.of(BLOQUE)));
        assertThrows(IllegalArgumentException.class, () -> new Grupo(1, List.of()));
    }

    @Test
    void parUneCursoYGrupo() {
        Curso curso = new Curso("fisica", "FI1102", "Fisica general II", 3);
        Grupo grupo = new Grupo(4, List.of(BLOQUE));
        ParCursoGrupo par = new ParCursoGrupo(curso, grupo);

        assertSame(curso, par.curso());
        assertSame(grupo, par.grupo());
        assertThrows(NullPointerException.class, () -> new ParCursoGrupo(curso, null));
    }
}
