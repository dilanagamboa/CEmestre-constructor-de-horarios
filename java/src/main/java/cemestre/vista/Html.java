package cemestre.vista;

/** escape mínimo para textos que se muestran dentro de etiquetas html */
final class Html {

    private Html() {
    }

    static String escapar(String texto) {
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
