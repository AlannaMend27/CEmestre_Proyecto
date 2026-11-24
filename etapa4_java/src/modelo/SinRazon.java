package cemestre.modelo;

import java.util.List;

/** La combinacion cumple todas las reglas (en el JSON, razon = null). */
public final class SinRazon implements Razon {
    @Override
    public String regla() {
        return "ninguna";
    }

    @Override
    public List<String> detalle() {
        return List.of();
    }

    @Override
    public String describir() {
        return "Cumple todas las reglas";
    }

    @Override
    public boolean esViolacion() {
        return false;
    }

    @Override
    public String toString() {
        return describir();
    }
}
