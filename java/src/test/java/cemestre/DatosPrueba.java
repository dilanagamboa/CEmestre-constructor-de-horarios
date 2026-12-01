package cemestre;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.CombinacionRechazada;
import cemestre.modelo.CombinacionValida;
import cemestre.modelo.Curso;
import cemestre.modelo.Dia;
import cemestre.modelo.Grupo;
import cemestre.modelo.Horas;
import cemestre.modelo.ParCursoGrupo;
import java.util.List;

/** combinaciones reales 272 y 215 de los resultados de prolog, usadas en varias pruebas */
public final class DatosPrueba {

    private DatosPrueba() {
    }

    public static BloqueHorario bloque(Dia dia, String inicio, String fin) {
        return new BloqueHorario(dia, Horas.aMinutos(inicio), Horas.aMinutos(fin));
    }

    public static ParCursoGrupo par(String carrera, String codigo, String nombre, int creditos,
                                    int grupo, BloqueHorario... bloques) {
        return new ParCursoGrupo(new Curso(carrera, codigo, nombre, creditos),
                new Grupo(grupo, List.of(bloques)));
    }

    // válida: martes y jueves, 14 créditos
    public static CombinacionValida combinacion272() {
        return new CombinacionValida(272, List.of(
                par("computadores", "FI1102", "Fisica general II", 3, 1,
                        bloque(Dia.MARTES, "18:00", "19:50"), bloque(Dia.JUEVES, "18:00", "19:50")),
                par("computadores", "MA2104", "Calculo superior", 4, 2,
                        bloque(Dia.MARTES, "09:30", "11:20"), bloque(Dia.JUEVES, "09:30", "11:20")),
                par("fisica", "MA1103", "Calculo y algebra lineal", 4, 2,
                        bloque(Dia.MARTES, "13:00", "14:50"), bloque(Dia.JUEVES, "13:00", "14:50")),
                par("fisica", "FI2103", "Fisica general III", 3, 1,
                        bloque(Dia.MARTES, "15:00", "16:50"), bloque(Dia.JUEVES, "15:00", "16:50"))),
                14);
    }

    // rechazada por incompatibilidad, 12 créditos
    public static CombinacionRechazada combinacion215() {
        return new CombinacionRechazada(215, List.of(
                par("computadores", "FI1102", "Fisica general II", 3, 1,
                        bloque(Dia.MARTES, "18:00", "19:50"), bloque(Dia.JUEVES, "18:00", "19:50")),
                par("computadores", "MA2104", "Calculo superior", 4, 1,
                        bloque(Dia.MIERCOLES, "07:30", "09:20"), bloque(Dia.VIERNES, "07:30", "09:20")),
                par("fisica", "FI1102", "Fisica general II", 3, 4,
                        bloque(Dia.MARTES, "09:30", "11:20"), bloque(Dia.JUEVES, "09:30", "11:20")),
                par("fisica", "CS3404", "Seminario de etica para la ingenieria", 2, 1,
                        bloque(Dia.LUNES, "18:00", "20:50"))),
                12, "incompatibilidad", "Cursos incompatibles");
    }
}
