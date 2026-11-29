package cemestre.carga;

import java.util.List;

/** curso del catálogo de c, tal como viene en el archivo */
record CursoLeido(String carrera, String codigo, String nombre, int creditos, List<GrupoLeido> grupos) {

    CursoLeido {
        grupos = List.copyOf(grupos);
    }

    record GrupoLeido(int numero, List<BloqueLeido> bloques) {

        GrupoLeido {
            bloques = List.copyOf(bloques);
        }
    }

    // día con código del catálogo ("MON") y horas en texto ("07:30")
    record BloqueLeido(String dia, String inicio, String fin) {
    }
}
