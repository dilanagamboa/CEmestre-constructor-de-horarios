package cemestre.carga;

import cemestre.carga.RegistroProlog.ParLeido;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** lee la salida json lines de prolog, un objeto por línea */
final class LectorResultadosProlog {

    List<RegistroProlog> leer(Path archivo) throws ErrorCarga {
        List<RegistroProlog> registros = new ArrayList<>();
        try (BufferedReader entrada = Files.newBufferedReader(archivo)) {
            String texto;
            int linea = 0;
            while ((texto = entrada.readLine()) != null) {
                linea++;
                // las líneas en blanco se ignoran y cada error indica su número de línea
                if (!texto.isBlank()) {
                    int numero = linea;
                    registros.add(registro(CamposJson.de(texto, m -> new ErrorCarga(archivo, numero, m))));
                }
            }
        } catch (IOException e) {
            throw ErrorCarga.deLectura(archivo, e);
        }
        if (registros.isEmpty()) {
            throw new ErrorCarga(archivo, 0, "el archivo está vacío");
        }
        return registros;
    }

    private static RegistroProlog registro(CamposJson campos) throws ErrorCarga {
        List<ParLeido> pares = new ArrayList<>();
        for (CamposJson par : campos.objetos("cursos")) {
            pares.add(new ParLeido(par.texto("carrera"), par.texto("codigo"), par.entero("grupo")));
        }
        return new RegistroProlog(campos.entero("id"), pares, campos.booleano("cumple"),
                campos.texto("razon"), campos.texto("razon_descripcion"), campos.entero("creditos_totales"));
    }
}
