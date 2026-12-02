package criterios;
import modelo.BloqueHorario;
import modelo.Combinacion;
import modelo.Dia;

/* Criterio que busca las combinaciones con menos dias que terminan clase despues de las 18:00. */
public final class HorasNocturnas extends CriterioPorMetrica {
    /* Hora limite fija: 18:00 */
    private static final int HORA_LIMITE_MIN = 18 * 60;

    @Override
    public String nombre() {
        return "Menos clases nocturnas (después de las 18:00)";
    }

    /** Cantidad de dias en los que alguna clase termina despues de las 18:00. */
    @Override
    protected double metrica(Combinacion c) {
        int diasTardios = 0;
        for (Dia dia : Dia.values()) {
            boolean hayClaseTardia = false;
            for (BloqueHorario b : c.bloques()) {
                if (b.getDia() == dia && b.getFinMin() > HORA_LIMITE_MIN) {
                    hayClaseTardia = true;
                }
            }
            if (hayClaseTardia) {
                diasTardios++;
            }
        }
        return diasTardios;
    }

    /* si empatan en dias tardios, gana la que tenga menos minutos de clase despues de las 18:00 */
    @Override
    protected int desempatar(Combinacion a, Combinacion b) {
        int porMinutos = Integer.compare(minutosTardios(a), minutosTardios(b));
        return porMinutos != 0 ? porMinutos : super.desempatar(a, b);
    }

    /* calcular los minutos de clase que caen despues de las 18:00, sumando todos los bloques. */
    private int minutosTardios(Combinacion c) {
        int total = 0;
        for (BloqueHorario b : c.bloques()) {
            if (b.getFinMin() > HORA_LIMITE_MIN) {
                int desde = Math.max(b.getInicioMin(), HORA_LIMITE_MIN);
                total += b.getFinMin() - desde;
            }
        }
        return total;
    }
}