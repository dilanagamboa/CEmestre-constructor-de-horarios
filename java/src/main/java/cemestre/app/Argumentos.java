package cemestre.app;

import cemestre.carga.CatalogosPredeterminados;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** argumentos de la línea de comandos: rutas de prolog y de los catálogos de c */
final class Argumentos {

    private final boolean consola;
    private final Path resultados;
    private final List<Path> catalogos;

    private Argumentos(boolean consola, Path resultados, List<Path> catalogos) {
        this.consola = consola;
        this.resultados = resultados;
        this.catalogos = List.copyOf(catalogos);
    }

    /**
     * interpreta las opciones. una ruta sin opción se toma como resultados de
     * prolog y las siguientes como catálogos de c
     */
    static Argumentos leer(String[] args) {
        boolean consola = false;
        Path resultados = null;
        List<Path> catalogos = new ArrayList<>();

        for (int i = 0; i < args.length; i++) {
            String argumento = args[i];
            switch (argumento) {
                case "--consola" -> consola = true;
                case "--resultados" -> {
                    i = siguiente(args, i, "--resultados");
                    resultados = Path.of(args[i]);
                }
                case "--catalogo" -> {
                    i = siguiente(args, i, "--catalogo");
                    catalogos.add(Path.of(args[i]));
                }
                default -> {
                    if (argumento.startsWith("--")) {
                        throw new IllegalArgumentException("opción desconocida: " + argumento);
                    }
                    if (resultados == null) {
                        resultados = Path.of(argumento);
                    } else {
                        catalogos.add(Path.of(argumento));
                    }
                }
            }
        }

        // sin catálogos explícitos se buscan los de c en la carpeta data
        if (resultados != null && catalogos.isEmpty()) {
            catalogos.addAll(CatalogosPredeterminados.buscar());
        }
        return new Argumentos(consola, resultados, catalogos);
    }

    // avanza al valor de una opción y falla si la opción quedó al final
    private static int siguiente(String[] args, int actual, String opcion) {
        int siguiente = actual + 1;
        if (siguiente >= args.length) {
            throw new IllegalArgumentException("falta el valor de " + opcion);
        }
        return siguiente;
    }

    boolean consola() {
        return consola;
    }

    Path resultados() {
        return resultados;
    }

    List<Path> catalogos() {
        return catalogos;
    }
}
