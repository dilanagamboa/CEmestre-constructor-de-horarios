package cemestre.modelo;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** conversión entre texto "HH:MM" y minutos desde las 00:00 */

public final class Horas {

    public static final int MINUTOS_DIA = 24 * 60;

    private static final Pattern FORMATO = Pattern.compile("([01]\\d|2[0-3]):([0-5]\\d)");

    private Horas() {
    }

    public static int aMinutos(String hora) {
        Matcher partes = FORMATO.matcher(Objects.requireNonNull(hora, "hora"));
        if (!partes.matches()) {
            throw new IllegalArgumentException("hora inválida: " + hora);
        }
        return Integer.parseInt(partes.group(1)) * 60 + Integer.parseInt(partes.group(2));
    }

    public static String aTexto(int minutos) {
        if (minutos < 0 || minutos > MINUTOS_DIA) {
            throw new IllegalArgumentException("minutos fuera del día: " + minutos);
        }
        return String.format("%02d:%02d", minutos / 60, minutos % 60);
    }
}
