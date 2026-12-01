package cemestre.carga;

import cemestre.carga.CursoLeido.BloqueLeido;
import cemestre.carga.CursoLeido.GrupoLeido;
import cemestre.carga.RegistroProlog.ParLeido;
import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Curso;
import cemestre.modelo.Dia;
import cemestre.modelo.Grupo;
import cemestre.modelo.Horas;
import cemestre.modelo.ParCursoGrupo;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** índice del catálogo de c por carrera y código, para cruzar los pares de prolog */
final class CatalogoCursos {

    private final Map<String, Map<String, CursoLeido>> cursos;

    private CatalogoCursos(Map<String, Map<String, CursoLeido>> cursos) {
        this.cursos = cursos;
    }

    // índice carrera -> código -> curso para buscar cada par en tiempo constante
    static CatalogoCursos de(List<CursoLeido> cursos) {
        Map<String, Map<String, CursoLeido>> indice = new HashMap<>();
        for (CursoLeido curso : cursos) {
            indice.computeIfAbsent(curso.carrera(), carrera -> new HashMap<>()).put(curso.codigo(), curso);
        }
        return new CatalogoCursos(indice);
    }

    /** busca el curso y el grupo de un par de prolog y arma el par del modelo */
    ParCursoGrupo resolver(ParLeido par, Path origen) throws ErrorCarga {
        CursoLeido curso = buscar(par);
        if (curso == null) {
            throw error(origen, "el curso '" + par.carrera() + "-" + par.codigo()
                    + "' de prolog no aparece en el catálogo de c");
        }
        GrupoLeido grupo = buscarGrupo(curso, par.grupo());
        if (grupo == null) {
            throw error(origen, "el grupo " + par.grupo() + " del curso '" + par.carrera() + "-"
                    + par.codigo() + "' no aparece en el catálogo de c");
        }
        if (grupo.bloques().isEmpty()) {
            throw error(origen, "el grupo " + par.grupo() + " del curso '" + par.carrera() + "-"
                    + par.codigo() + "' no tiene bloques de horario en el catálogo de c");
        }
        try {
            return new ParCursoGrupo(
                    new Curso(curso.carrera(), curso.codigo(), curso.nombre(), curso.creditos()),
                    new Grupo(grupo.numero(), bloques(grupo)));
        } catch (IllegalArgumentException e) {
            throw error(origen, "datos inválidos del curso '" + par.carrera() + "-" + par.codigo()
                    + "' en el catálogo de c: " + e.getMessage());
        }
    }

    private CursoLeido buscar(ParLeido par) {
        Map<String, CursoLeido> porCodigo = cursos.get(par.carrera());
        return porCodigo == null ? null : porCodigo.get(par.codigo());
    }

    private static GrupoLeido buscarGrupo(CursoLeido curso, int numero) {
        for (GrupoLeido grupo : curso.grupos()) {
            if (grupo.numero() == numero) {
                return grupo;
            }
        }
        return null;
    }

    // convierte día y horas en texto del catálogo a días y minutos del modelo
    private static List<BloqueHorario> bloques(GrupoLeido grupo) {
        List<BloqueHorario> bloques = new ArrayList<>();
        for (BloqueLeido bloque : grupo.bloques()) {
            bloques.add(new BloqueHorario(Dia.desdeCodigo(bloque.dia()),
                    Horas.aMinutos(bloque.inicio()), Horas.aMinutos(bloque.fin())));
        }
        return bloques;
    }

    private static ErrorCarga error(Path origen, String mensaje) {
        return new ErrorCarga(origen, 0, mensaje);
    }
}
