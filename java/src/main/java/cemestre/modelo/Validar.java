package cemestre.modelo;

import java.util.List;
import java.util.Objects;

/** validaciones comunes de los constructores del modelo */

final class Validar {

    private Validar() {
    }

    static String texto(String valor, String campo) {
        Objects.requireNonNull(valor, campo);
        if (valor.isBlank()) {
            throw new IllegalArgumentException(campo + " no puede estar vacío");
        }
        return valor;
    }

    static int positivo(int valor, String campo) {
        if (valor <= 0) {
            throw new IllegalArgumentException(campo + " debe ser positivo: " + valor);
        }
        return valor;
    }

    static int noNegativo(int valor, String campo) {
        if (valor < 0) {
            throw new IllegalArgumentException(campo + " no puede ser negativo: " + valor);
        }
        return valor;
    }

    // copia inmutable, así nadie modifica la lista desde afuera
    static <T> List<T> listaNoVacia(List<T> valores, String campo) {
        List<T> copia = List.copyOf(Objects.requireNonNull(valores, campo));
        if (copia.isEmpty()) {
            throw new IllegalArgumentException(campo + " no puede estar vacía");
        }
        return copia;
    }
}
