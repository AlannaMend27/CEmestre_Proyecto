package cemestre.modelo;

import java.util.List;

/** Hay mas cursos de una misma area de los permitidos. */
public final class RazonArea extends RazonBase {
    public RazonArea(List<String> detalle) {
        super("area", detalle);
    }

    public String area() {
        return detalle().get(0);
    }

    @Override
    public String describir() {
        return "Límite por área: hay demasiados cursos del área " + area();
    }
}
