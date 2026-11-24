package cemestre.modelo;

import java.util.List;

/** La combinacion incluye los dos cursos de un par incompatible. */
public final class RazonIncompatibilidad extends RazonBase {
    public RazonIncompatibilidad(List<String> detalle) {
        super("incompatibilidad", detalle);
    }

    public String cursoA() {
        return detalle().get(0);
    }

    public String cursoB() {
        return detalle().get(1);
    }

    @Override
    public String describir() {
        return "Incompatibilidad: " + cursoA() + " y " + cursoB() + " no pueden llevarse juntos";
    }
}
