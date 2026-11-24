package cemestre.modelo;

import java.util.List;

/** Motivo por el que una combinacion cumple o no la politica. Las subclases se comportan distinto. */
public interface Razon {
    /** Nombre de la regla segun el JSON de Prolog: balance, area, incompatibilidad o ninguna. */
    String regla();

    /** Datos de la violacion: [carrera], [area] o [cursoA, cursoB]. Vacio si cumple. */
    List<String> detalle();

    /** Explicacion legible para mostrar en la interfaz. */
    String describir();

    /** true si la razon es una regla violada. */
    boolean esViolacion();
}
