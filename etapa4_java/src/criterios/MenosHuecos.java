package criterios;
import modelo.BloqueHorario;
import modelo.Combinacion;
import modelo.Dia;

/* Criterio que busca las combinaciones con menos tiempo de espera entre clases del mismo dia. */
public final class MenosHuecos extends CriterioPorMetrica {

    @Override
    public String nombre() {
        return "Menos huecos";
    }

     /* Minutos totales de espera entre clases, sumados todos los dias. */
    @Override
    protected double metrica(Combinacion c) {
        int totalHuecos = 0;
        for (Dia dia : Dia.values()) {
            /*calcular  los huecos de cada dia */
            totalHuecos += huecosDelDia(c, dia);
        }
        return totalHuecos;
    }

    /** Minutos de espera de un solo dia. Si no hay clases ese dia, devuelve 0. */
    private int huecosDelDia(Combinacion c, Dia dia) {

        int primerInicio = Integer.MAX_VALUE;
        int ultimoFin = 0;
        int minutosEnClase = 0;

        for (BloqueHorario b : c.bloques()) {
            if (b.getDia() == dia) {
                if (b.getInicioMin() < primerInicio) {
                    primerInicio = b.getInicioMin();
                }
                if (b.getFinMin() > ultimoFin) {
                    ultimoFin = b.getFinMin();
                }
                minutosEnClase += b.duracionMin();
            }
        }

        if (minutosEnClase == 0) {
            return 0;   // ese dia no hay clases
        }

        /* Se retorna la diferencia entre la cantidad de horas en la U y los minutos que si se pasaron en clase */
        return (ultimoFin - primerInicio) - minutosEnClase;
    }
}