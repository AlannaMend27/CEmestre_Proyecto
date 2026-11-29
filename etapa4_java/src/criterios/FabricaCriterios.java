package  criterios;
import java.util.List;

/* Clase que implementa el patron factory en la seccion de criterios */
/* Lugar que conoce todos los criterios y los da a interfaz */

public final class FabricaCriterios{
    /*Limite para el c5riterio que busca evitar las clases nocturnas (6pm) */
    public static final int HORA_LIMITE_DEFECTO_MIN = 18 * 60;

    private FabricaCriterios() {
    }

    /** Criterios que se ofrecen en el selector, en el orden en que aparecen. */
    public static List<CriterioOrden> criteriosDisponibles() {
        return List.of(
                new MenosDias(),
                new MenosHuecos(),
                new HoraPromedioInicio(),
                new HorasNocturnas());
    }
}