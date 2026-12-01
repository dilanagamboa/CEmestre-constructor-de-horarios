package cemestre.modelo;

/** curso del plan de una carrera, identificado por carrera y código */
public final class Curso {

    private final String carrera;
    private final String codigo;
    private final String nombre;
    private final int creditos;

    public Curso(String carrera, String codigo, String nombre, int creditos) {
        this.carrera = Validar.texto(carrera, "carrera");
        this.codigo = Validar.texto(codigo, "codigo");
        this.nombre = Validar.texto(nombre, "nombre");
        this.creditos = Validar.noNegativo(creditos, "creditos");
    }

    public String carrera() {
        return carrera;
    }

    public String codigo() {
        return codigo;
    }

    public String nombre() {
        return nombre;
    }

    public int creditos() {
        return creditos;
    }
}
