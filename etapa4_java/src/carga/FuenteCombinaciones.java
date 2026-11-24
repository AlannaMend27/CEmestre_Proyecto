package cemestre.carga;

import cemestre.modelo.Combinacion;
import java.io.IOException;
import java.util.List;

/**
 * Interfaz "objetivo" del patron Adapter: el resto del programa pide
 * combinaciones del dominio sin saber en que formato vienen los archivos.
 */
public interface FuenteCombinaciones {
    List<Combinacion> cargar() throws IOException;
}
