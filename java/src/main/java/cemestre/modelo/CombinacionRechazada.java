package cemestre.modelo;

import java.util.List;

/** combinación que viola una regla: guarda el código y el texto que dio prolog */

public final class CombinacionRechazada extends Combinacion {

    private final String codigoRegla;
    private final String razon;

    public CombinacionRechazada(int id, List<ParCursoGrupo> pares, int creditosTotales,
                                String codigoRegla, String razon) {
        super(id, pares, creditosTotales);
        this.codigoRegla = Validar.texto(codigoRegla, "codigoRegla");
        this.razon = Validar.texto(razon, "razon");
    }

    public String codigoRegla() {
        return codigoRegla;
    }

    @Override
    public String estado() {
        return "Rechazada";
    }

    @Override
    public String razon() {
        return razon;
    }

    @Override
    public String descripcion() {
        return encabezado() + ": " + razon;
    }
}
