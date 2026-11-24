package cemestre.modelo;

import java.util.List;

/** Una carrera supera su porcentaje maximo de creditos. */
public final class RazonBalance extends RazonBase {
    public RazonBalance(List<String> detalle) {
        super("balance", detalle);
    }

    public String carrera() {
        return detalle().get(0);
    }

    @Override
    public String describir() {
        return "Balance entre carreras: " + carrera() + " supera su porcentaje máximo de créditos";
    }
}
