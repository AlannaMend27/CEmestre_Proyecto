package cemestre.modelo;

import java.util.List;

/** Parte comun de las razones: guarda la regla y el detalle. Cada subclase redacta su propio texto. */
public abstract class RazonBase implements Razon {
    private final String regla;
    private final List<String> detalle;

    protected RazonBase(String regla, List<String> detalle) {
        this.regla = regla;
        this.detalle = List.copyOf(detalle);
    }

    @Override
    public String regla() {
        return regla;
    }

    @Override
    public List<String> detalle() {
        return detalle;
    }

    @Override
    public boolean esViolacion() {
        return true;
    }

    @Override
    public String toString() {
        return describir();
    }
}
