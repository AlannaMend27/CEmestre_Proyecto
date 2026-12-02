package criterios;
import modelo.Combinacion;

public abstract class CriterioPorMetrica implements CriterioOrden{

    /* resultado (en numero) de cada combinacion de acuerdo con el cirterio utilizado */
    protected abstract double metrica(Combinacion c);

    /*En caso de empate entre las metricas, desempate por numero de id (esto para buscar no hacerlo random) */
    protected int desempatar(Combinacion a, Combinacion b){
        return Integer.compare(a.getId(), b.getId());
    }

    /* algoritmo de comparacion */
    @Override 
    public final int compare(Combinacion a, Combinacion b){
        int porMetrica = Double.compare(metrica(a), metrica(b));

        /* verificar si hubo empate */
        if (porMetrica != 0) {
            return porMetrica;
        }
        return desempatar(a, b);
    }

    /* mostrar el nombre del criterio */
    @Override 
    public String toString(){
        return nombre();
    }
}