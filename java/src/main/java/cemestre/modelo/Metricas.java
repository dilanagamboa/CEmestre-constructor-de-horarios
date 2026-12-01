package cemestre.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * métricas de una combinación calculadas una sola vez al cargarla. no se
 * recalculan choques ni se valida la política: solo se resumen los bloques que
 * ya vienen en los pares curso-grupo.
 */
public final class Metricas {

    private final int dias;
    private final int minutosHueco;
    private final double minutosInicioPromedio;
    private final double minutosSalidaPromedio;
    private final Map<String, Integer> creditosPorCarrera;

    private Metricas(int dias, int minutosHueco, double minutosInicioPromedio,
                     double minutosSalidaPromedio, Map<String, Integer> creditosPorCarrera) {
        this.dias = dias;
        this.minutosHueco = minutosHueco;
        this.minutosInicioPromedio = minutosInicioPromedio;
        this.minutosSalidaPromedio = minutosSalidaPromedio;
        this.creditosPorCarrera = Collections.unmodifiableMap(new TreeMap<>(creditosPorCarrera));
    }

    /** agrupa los bloques por día y resume días, huecos y horas promedio */
    public static Metricas calcular(List<ParCursoGrupo> pares) {
        Objects.requireNonNull(pares, "pares");

        Map<Dia, List<BloqueHorario>> bloquesPorDia = new EnumMap<>(Dia.class);
        Map<String, Integer> creditosPorCarrera = new TreeMap<>();

        // créditos por carrera y bloques de todos los cursos separados por día
        for (ParCursoGrupo par : pares) {
            creditosPorCarrera.merge(par.curso().carrera(), par.curso().creditos(), Integer::sum);
            for (BloqueHorario bloque : par.grupo().bloques()) {
                bloquesPorDia.computeIfAbsent(bloque.dia(), dia -> new ArrayList<>()).add(bloque);
            }
        }

        int minutosHueco = 0;
        double sumaInicio = 0;
        double sumaSalida = 0;
        int dias = bloquesPorDia.size();

        // en cada día: el primer bloque da el inicio, el fin más tardío da la salida
        // y el espacio entre un bloque y el siguiente suma minutos de hueco
        for (List<BloqueHorario> bloques : bloquesPorDia.values()) {
            bloques.sort((a, b) -> Integer.compare(a.inicio(), b.inicio()));
            sumaInicio += bloques.get(0).inicio();
            int finAnterior = -1;
            for (BloqueHorario bloque : bloques) {
                if (finAnterior >= 0 && bloque.inicio() > finAnterior) {
                    minutosHueco += bloque.inicio() - finAnterior;
                }
                finAnterior = Math.max(finAnterior, bloque.fin());
            }
            sumaSalida += finAnterior;
        }

        // promedio entre los días con clases, no entre los seis de la semana
        double inicioPromedio = dias == 0 ? 0 : sumaInicio / dias;
        double salidaPromedio = dias == 0 ? 0 : sumaSalida / dias;
        return new Metricas(dias, minutosHueco, inicioPromedio, salidaPromedio, creditosPorCarrera);
    }

    public int dias() {
        return dias;
    }

    public int minutosHueco() {
        return minutosHueco;
    }

    public double minutosInicioPromedio() {
        return minutosInicioPromedio;
    }

    public double minutosSalidaPromedio() {
        return minutosSalidaPromedio;
    }

    public String horaInicioTexto() {
        return dias == 0 ? "-" : Horas.aTexto((int) Math.round(minutosInicioPromedio));
    }

    public String horaSalidaTexto() {
        return dias == 0 ? "-" : Horas.aTexto((int) Math.round(minutosSalidaPromedio));
    }

    public Map<String, Integer> creditosPorCarrera() {
        return creditosPorCarrera;
    }

    public int creditosDe(String carrera) {
        return creditosPorCarrera.getOrDefault(carrera, 0);
    }

    public Set<String> carreras() {
        return Collections.unmodifiableSet(new TreeSet<>(creditosPorCarrera.keySet()));
    }
}
