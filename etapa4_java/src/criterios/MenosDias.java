package criterios;
import java.util.EnumSet;
import java.util.Set;

import modelo.BloqueHorario;
import modelo.Combinacion;
import modelo.Dia;

/* Criterio que busca las combinaciones que obligan a ir al TEC la menor cantidad de dia */
public final class MenosDias extends CriterioPorMetrica {

    @Override
    public String nombre() {
        return "Menos días en el TEC";
    }

    /** Cantidad de dias distintos en los que hay al menos un bloque de clase. */
    @Override
    protected double metrica(Combinacion c) {
        Set<Dia> dias = EnumSet.noneOf(Dia.class);
        for (BloqueHorario b : c.bloques()) {
            dias.add(b.getDia());
        }
        return dias.size();
    }
}