package cemestre.carga;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * lectura tipada de un objeto json: cada campo faltante o de otro tipo se
 * convierte en un ErrorCarga con la ruta exacta del campo
 */
final class CamposJson {

    private final JsonObject objeto;
    private final String ruta;
    private final Function<String, ErrorCarga> error;

    private CamposJson(JsonObject objeto, String ruta, Function<String, ErrorCarga> error) {
        this.objeto = objeto;
        this.ruta = ruta;
        this.error = error;
    }

    // error recibe el mensaje y arma el ErrorCarga con el archivo y la línea de quien llama
    static CamposJson de(String texto, Function<String, ErrorCarga> error) throws ErrorCarga {
        JsonElement raiz;
        try {
            raiz = JsonParser.parseString(texto);
        } catch (JsonParseException e) {
            throw error.apply("json corrupto: la línea no es un objeto JSON válido");
        }
        if (!raiz.isJsonObject()) {
            throw error.apply("se esperaba un objeto json");
        }
        return new CamposJson(raiz.getAsJsonObject(), "", error);
    }

    // admite texto vacío, el modelo decide si lo acepta
    String texto(String campo) throws ErrorCarga {
        JsonPrimitive valor = primitivo(campo, "un texto");
        if (!valor.isString()) {
            throw invalido(campo, "un texto");
        }
        return valor.getAsString();
    }

    int entero(String campo) throws ErrorCarga {
        JsonPrimitive valor = primitivo(campo, "un entero");
        if (!valor.isNumber()) {
            throw invalido(campo, "un entero");
        }
        // rechaza decimales como 3.5 en lugar de truncarlos
        try {
            return valor.getAsBigDecimal().intValueExact();
        } catch (ArithmeticException e) {
            throw invalido(campo, "un entero");
        }
    }

    boolean booleano(String campo) throws ErrorCarga {
        JsonPrimitive valor = primitivo(campo, "un booleano");
        if (!valor.isBoolean()) {
            throw invalido(campo, "un booleano");
        }
        return valor.getAsBoolean();
    }

    // lista de objetos anidados, cada uno conserva su ruta para los mensajes de error
    List<CamposJson> objetos(String campo) throws ErrorCarga {
        JsonElement valor = objeto.get(campo);
        if (valor == null || !valor.isJsonArray()) {
            throw invalido(campo, "una lista");
        }
        JsonArray lista = valor.getAsJsonArray();
        List<CamposJson> elementos = new ArrayList<>(lista.size());
        for (int i = 0; i < lista.size(); i++) {
            String rutaElemento = ruta + campo + "[" + i + "]";
            if (!lista.get(i).isJsonObject()) {
                throw error.apply("el elemento '" + rutaElemento + "' no es un objeto");
            }
            elementos.add(new CamposJson(lista.get(i).getAsJsonObject(), rutaElemento + ".", error));
        }
        return elementos;
    }

    private JsonPrimitive primitivo(String campo, String esperado) throws ErrorCarga {
        JsonElement valor = objeto.get(campo);
        if (valor == null || !valor.isJsonPrimitive()) {
            throw invalido(campo, esperado);
        }
        return valor.getAsJsonPrimitive();
    }

    private ErrorCarga invalido(String campo, String esperado) {
        return error.apply("el campo '" + ruta + campo + "' falta o no es " + esperado);
    }
}
