package cemestre.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Una combinacion de grupos evaluada por Prolog: es valida o esta rechazada con una razon. */
public final class Combinacion {
    private final int id;
    private final int creditosTotales;
    private final List<Grupo> grupos;
    private final Razon razon;

    public Combinacion(int id, int creditosTotales, List<Grupo> grupos, Razon razon) {
        this.id = id;
        this.creditosTotales = creditosTotales;
        this.grupos = List.copyOf(grupos);
        this.razon = Objects.requireNonNull(razon);
    }

    public int getId() {
        return id;
    }

    public int getCreditosTotales() {
        return creditosTotales;
    }

    public List<Grupo> getGrupos() {
        return grupos;
    }

    public Razon getRazon() {
        return razon;
    }

    public boolean cumple() {
        return !razon.esViolacion();
    }

    /** Todos los bloques de todos los grupos, en el orden de los grupos. */
    public List<BloqueHorario> bloques() {
        List<BloqueHorario> res = new ArrayList<>();
        for (Grupo g : grupos) {
            res.addAll(g.getBloques());
        }
        return res;
    }

    @Override
    public String toString() {
        return "Combinación " + id + " (" + creditosTotales + " créditos): " + razon.describir();
    }
}
