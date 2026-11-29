package criterios;
import java.util.Comparator;

import modelo.Combinacion;

/* Contrato comun de todos los criterios de orden, quin ordena depende es esta interfaz*/
/*Esta es la implementacion del Patron Strategy ya que permite intercambiar el criterio en ejecucion */

public interface CriterioOrden extends Comparator<Combinacion>{
    /* texto que se obtiene de la interfaz grafica */
    String nombre();
}