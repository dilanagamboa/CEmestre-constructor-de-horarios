package cemestre.carga;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

/** error controlado al cargar un archivo de entrada, indica archivo y línea */
public final class ErrorCarga extends Exception {

    private static final long serialVersionUID = 1L;

    private final String archivo;
    private final int linea;

    // linea 0 significa que el error es del archivo completo
    public ErrorCarga(Path archivo, int linea, String mensaje) {
        this(archivo, linea, mensaje, null);
    }

    private ErrorCarga(Path archivo, int linea, String mensaje, Throwable causa) {
        super(archivo + (linea > 0 ? ":" + linea : "") + ": " + mensaje, causa);
        this.archivo = archivo.toString();
        this.linea = linea;
    }

    // traduce los errores de entrada y salida a un mensaje claro para el usuario
    static ErrorCarga deLectura(Path archivo, IOException causa) {
        String mensaje = causa instanceof NoSuchFileException
                ? "el archivo no existe"
                : "no se pudo leer el archivo (" + causa.getMessage() + ")";
        return new ErrorCarga(archivo, 0, mensaje, causa);
    }

    public String archivo() {
        return archivo;
    }

    public int linea() {
        return linea;
    }
}
