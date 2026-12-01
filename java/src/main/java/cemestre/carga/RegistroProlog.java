package cemestre.carga;

import java.util.List;

/** una línea de la salida de prolog, tal como viene en el archivo */
record RegistroProlog(int id, List<ParLeido> pares, boolean cumple, String razon,
                      String razonDescripcion, int creditosTotales) {

    RegistroProlog {
        pares = List.copyOf(pares);
    }

    /** par curso-grupo de prolog, la llave del cruce con el catálogo de c */
    record ParLeido(String carrera, String codigo, int grupo) {
    }
}
